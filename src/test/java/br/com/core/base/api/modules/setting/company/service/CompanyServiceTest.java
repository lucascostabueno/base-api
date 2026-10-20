package br.com.core.base.api.modules.setting.company.service;

import br.com.core.base.api.common.exception.BadRequestException;
import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import br.com.core.base.api.common.multitenancy.TenantContext;
import br.com.core.base.api.common.multitenancy.TenantScope;
import br.com.core.base.api.modules.setting.company.domain.Company;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import br.com.core.base.api.modules.setting.company.dto.CompanyRequest;
import br.com.core.base.api.modules.setting.company.mapper.CompanyMapper;
import br.com.core.base.api.modules.setting.company.repository.CompanyAddressRepository;
import br.com.core.base.api.modules.setting.company.repository.CompanyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CompanyServiceTest {

  private static final UUID TENANT = UUID.randomUUID();
  private static final UUID PARENT = UUID.randomUUID();
  private static final UUID OTHER = UUID.randomUUID();

  private final CompanyRepository repository = mock(CompanyRepository.class);
  private final CompanyMapper mapper = mock(CompanyMapper.class);
  private final CompanyAddressRepository addressRepository = mock(CompanyAddressRepository.class);

  private final CompanyHierarchyService hierarchyService = mock(CompanyHierarchyService.class);

  private final CompanyService service =
      new CompanyService(repository, mapper, addressRepository, hierarchyService);

  @BeforeEach
  void setUp() {
    when(mapper.toEntity(any())).thenAnswer(invocation -> new Company());
    when(mapper.toAddressEntity(any())).thenAnswer(invocation -> new CompanyAddress());
    when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
  }

  @Test
  void matrixAlwaysCreatesBranchesLinkedToItself() {
    createAs(new TenantScope.Matrix(TENANT), Optional.empty());

    assertThat(savedCompany().getParentId()).isEqualTo(TENANT);
  }

  @Test
  void creatingBranchInvalidatesTheCachedBranchesOfItsMatrix() {
    createAs(new TenantScope.Matrix(TENANT), Optional.empty());

    verify(hierarchyService).evictBranchIds(TENANT);
  }

  @Test
  void matrixCannotCreateBranchUnderAnotherCompany() {
    assertThatThrownBy(() -> createAs(new TenantScope.Matrix(TENANT), Optional.of(OTHER)))
        .isInstanceOf(TenantAccessDeniedException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void branchCannotCreateCompanies() {
    assertThatThrownBy(() -> createAs(new TenantScope.Branch(TENANT, PARENT), Optional.empty()))
        .isInstanceOf(TenantAccessDeniedException.class);
  }

  @Test
  void globalOperatorCreatesTopLevelCompanyByDefault() {
    createAs(new TenantScope.Global(TENANT, TENANT), Optional.empty());

    assertThat(savedCompany().getParentId()).isNull();
  }

  @Test
  void globalOperatorCannotNestBranchesUnderABranch() {
    Company branch = new Company();
    branch.setId(OTHER);
    branch.setParentId(PARENT);
    when(repository.findById(OTHER)).thenReturn(Optional.of(branch));

    assertThatThrownBy(() -> createAs(new TenantScope.Global(TENANT, TENANT), Optional.of(OTHER)))
        .isInstanceOf(BadRequestException.class);
  }

  @Test
  void updateCannotMoveCompanyToAnotherParent() {
    givenBranch(OTHER, PARENT);

    assertThatThrownBy(
        () -> updateAs(new TenantScope.Global(TENANT, TENANT), OTHER, Optional.of(TENANT)))
        .isInstanceOf(BadRequestException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void updateCannotTurnTopLevelCompanyIntoBranch() {
    Company matrix = new Company();
    matrix.setId(OTHER);
    when(repository.findById(OTHER)).thenReturn(Optional.of(matrix));

    assertThatThrownBy(
        () -> updateAs(new TenantScope.Global(TENANT, TENANT), OTHER, Optional.of(PARENT)))
        .isInstanceOf(BadRequestException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void updateAcceptsOmittedOrUnchangedParent() {
    givenBranch(OTHER, PARENT);
    TenantScope matrix = new TenantScope.Matrix(PARENT);

    updateAs(matrix, OTHER, Optional.empty());
    updateAs(matrix, OTHER, Optional.of(PARENT));

    verify(repository, times(2)).save(any());
  }

  @Test
  void userCannotDeleteTheCompanyOfItsOwnContext() {
    Company company = new Company();
    company.setId(TENANT);
    when(repository.findById(TENANT)).thenReturn(Optional.of(company));

    assertThatThrownBy(() -> TenantContext.callWithin(new TenantScope.Matrix(TENANT), () -> {
      service.delete(TENANT);
      return null;
    })).isInstanceOf(TenantAccessDeniedException.class);
    verify(repository, never()).delete(any(Company.class));
  }

  private void createAs(TenantScope scope, Optional<UUID> parentId) {
    CompanyRequest request = new CompanyRequest("Empresa", "Empresa LTDA", "00000000000191", null,
        parentId.orElse(null));
    TenantContext.callWithin(scope, () -> service.create(request));
  }

  private void updateAs(TenantScope scope, UUID id, Optional<UUID> parentId) {
    CompanyRequest request = new CompanyRequest("Empresa", "Empresa LTDA", "00000000000191", null,
        parentId.orElse(null));
    TenantContext.callWithin(scope, () -> service.update(id, request));
  }

  private void givenBranch(UUID id, UUID parentId) {
    Company branch = new Company();
    branch.setId(id);
    branch.setParentId(parentId);
    when(repository.findById(id)).thenReturn(Optional.of(branch));
  }

  private Company savedCompany() {
    ArgumentCaptor<Company> captor = ArgumentCaptor.forClass(Company.class);
    verify(repository).save(captor.capture());
    return captor.getValue();
  }
}
