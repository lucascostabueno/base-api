package br.com.core.base.api.modules.setting.user.service;

import br.com.core.base.api.common.exception.ResourceNotFoundException;
import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import br.com.core.base.api.common.multitenancy.TenantAccessLevel;
import br.com.core.base.api.common.multitenancy.TenantContext;
import br.com.core.base.api.common.multitenancy.TenantScope;
import br.com.core.base.api.common.multitenancy.UserType;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import br.com.core.base.api.modules.registration.employee.repository.EmployeeRepository;
import br.com.core.base.api.modules.setting.company.service.CompanyHierarchyService;
import br.com.core.base.api.modules.setting.profile.domain.Profile;
import br.com.core.base.api.modules.setting.profile.repository.ProfileRepository;
import br.com.core.base.api.modules.setting.user.domain.User;
import br.com.core.base.api.modules.setting.user.dto.UserRequest;
import br.com.core.base.api.modules.setting.user.mapper.UserMapper;
import br.com.core.base.api.modules.setting.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

  private static final UUID TENANT = UUID.randomUUID();
  private static final UUID PARENT = UUID.randomUUID();
  private static final UUID PROFILE_ID = UUID.randomUUID();
  private static final UUID EMPLOYEE_ID = UUID.randomUUID();

  private final UserRepository repository = mock(UserRepository.class);
  private final UserMapper mapper = mock(UserMapper.class);
  private final ProfileRepository profileRepository = mock(ProfileRepository.class);
  private final EmployeeRepository employeeRepository = mock(EmployeeRepository.class);
  private final CompanyHierarchyService hierarchy = mock(CompanyHierarchyService.class);
  private final Profile profile = mock(Profile.class);
  private final Employee employee = mock(Employee.class);

  private final UserService service = new UserService(repository, mapper,
      mock(PasswordEncoder.class), profileRepository, employeeRepository, hierarchy);

  @BeforeEach
  void setUp() {
    when(mapper.toEntity(any())).thenAnswer(invocation -> new User());
    when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    when(profileRepository.findById(PROFILE_ID)).thenReturn(Optional.of(profile));
    when(employeeRepository.findById(EMPLOYEE_ID)).thenReturn(Optional.of(employee));
    when(profile.belongsTo(TENANT)).thenReturn(true);
    when(employee.belongsTo(TENANT)).thenReturn(true);
  }

  @Test
  void branchOperatorCannotCreateMatrixAdmin() {
    when(hierarchy.resolveAccessLevel(TENANT)).thenReturn(TenantAccessLevel.BRANCH);

    assertThatThrownBy(
        () -> createAs(new TenantScope.Branch(TENANT, PARENT), UserType.MATRIX_ADMIN))
        .isInstanceOf(TenantAccessDeniedException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void onlyGlobalOperatorCanCreateGlobalOperator() {
    assertThatThrownBy(() -> createAs(new TenantScope.Matrix(TENANT), UserType.GLOBAL_OPERATOR))
        .isInstanceOf(TenantAccessDeniedException.class);

    assertThatCode(() -> createAs(new TenantScope.Global(TENANT, TENANT), UserType.GLOBAL_OPERATOR))
        .doesNotThrowAnyException();
  }

  @Test
  void matrixAdminCanCreateUsersMatchingItsCompanyLevel() {
    when(hierarchy.resolveAccessLevel(TENANT)).thenReturn(TenantAccessLevel.MATRIX);

    assertThatCode(() -> createAs(new TenantScope.Matrix(TENANT), UserType.STANDALONE_USER))
        .doesNotThrowAnyException();
    assertThatThrownBy(() -> createAs(new TenantScope.Matrix(TENANT), UserType.BRANCH_OPERATOR))
        .isInstanceOf(TenantAccessDeniedException.class);
  }

  @Test
  void profileFromAnotherTenantIsTreatedAsNotFound() {
    when(hierarchy.resolveAccessLevel(TENANT)).thenReturn(TenantAccessLevel.MATRIX);
    when(profile.belongsTo(TENANT)).thenReturn(false);

    assertThatThrownBy(() -> createAs(new TenantScope.Matrix(TENANT), UserType.MATRIX_ADMIN))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(repository, never()).save(any());
  }

  @Test
  void nonGlobalScopeCannotModifyOrDeleteGlobalOperator() {
    UUID userId = UUID.randomUUID();
    User globalOperator = new User();
    globalOperator.setUserType(UserType.GLOBAL_OPERATOR);
    when(repository.findById(userId)).thenReturn(Optional.of(globalOperator));
    TenantScope matrix = new TenantScope.Matrix(TENANT);

    assertThatThrownBy(() -> TenantContext.callWithin(matrix,
        () -> service.update(userId, request(UserType.GLOBAL_OPERATOR))))
        .isInstanceOf(TenantAccessDeniedException.class);
    assertThatThrownBy(() -> TenantContext.callWithin(matrix, () -> {
      service.delete(userId);
      return null;
    })).isInstanceOf(TenantAccessDeniedException.class);
    verify(repository, never()).delete(any(User.class));
  }

  private void createAs(TenantScope scope, UserType requestedType) {
    TenantContext.callWithin(scope, () -> service.create(request(requestedType)));
  }

  private static UserRequest request(UserType userType) {
    return new UserRequest("username", "password", PROFILE_ID, EMPLOYEE_ID, userType);
  }
}
