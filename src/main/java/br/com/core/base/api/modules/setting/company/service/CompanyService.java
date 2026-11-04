package br.com.core.base.api.modules.setting.company.service;

import br.com.core.base.api.common.exception.BadRequestException;
import br.com.core.base.api.common.exception.ResourceNotFoundException;
import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import br.com.core.base.api.common.multitenancy.TenantContext;
import br.com.core.base.api.common.multitenancy.TenantScope;
import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.modules.setting.company.domain.Company;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import br.com.core.base.api.modules.setting.company.dto.CompanyRequest;
import br.com.core.base.api.modules.setting.company.dto.CompanyResponse;
import br.com.core.base.api.modules.setting.company.dto.CompanySearchFilter;
import br.com.core.base.api.modules.setting.company.mapper.CompanyMapper;
import br.com.core.base.api.modules.setting.company.repository.CompanyAddressRepository;
import br.com.core.base.api.modules.setting.company.repository.CompanyRepository;
import br.com.core.base.api.modules.setting.company.specification.CompanySpecs;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static br.com.core.base.api.common.constant.MessageConstants.*;
import static java.util.function.Predicate.not;

@Service
public class CompanyService extends
        BaseService<Company, CompanyRequest, CompanySearchFilter, CompanyResponse, CompanyRepository> {

    private final CompanyAddressRepository addressRepository;
    private final CompanyMapper companyMapper;
    private final CompanyHierarchyService hierarchyService;

    public CompanyService(CompanyRepository repository, CompanyMapper mapper,
                          CompanyAddressRepository addressRepository, CompanyHierarchyService hierarchyService) {
        super(repository, mapper);
        this.addressRepository = addressRepository;
        this.companyMapper = mapper;
        this.hierarchyService = hierarchyService;
    }

    @Override
    protected Specification<Company> buildSpecification(CompanySearchFilter filter) {
        return CompanySpecs.byFilter(filter);
    }

    @Override
    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        Company company = mapper.toEntity(request);
        company.setParent(resolveParent(Optional.ofNullable(request.parentId())).orElse(null));
        Company savedCompany = repository.save(company);
        evictBranchesOfParent(savedCompany);

        CompanyAddress address = companyMapper.toAddressEntity(request.address());
        address.setCompany(savedCompany);
        CompanyAddress savedAddress = addressRepository.save(address);

        return companyMapper.toResponseWithAddress(savedCompany, savedAddress);
    }

    @Override
    @Transactional
    public CompanyResponse update(UUID id, CompanyRequest request) {
        Company company = findEntityById(id);
        requireUnchangedParent(company, Optional.ofNullable(request.parentId()));

        mapper.updateEntity(request, company);
        Company updatedCompany = repository.save(company);

        CompanyAddress address = addressRepository.findByCompanyId(company.getId()).orElseGet(() -> {
            CompanyAddress newAddress = new CompanyAddress();
            newAddress.setCompany(updatedCompany);
            return newAddress;
        });
        companyMapper.updateAddressEntity(request.address(), address);
        CompanyAddress updatedAddress = addressRepository.save(address);

        return companyMapper.toResponseWithAddress(updatedCompany, updatedAddress);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Company company = findEntityById(id);

        if (TenantContext.require().tenantId().equals(company.getId()))
            throw new TenantAccessDeniedException(MSG_COMPANY_SELF_DELETE_FORBIDDEN);

        addressRepository.findByCompanyId(company.getId()).ifPresent(addressRepository::delete);
        repository.delete(company);
        evictBranchesOfParent(company);
    }

    private void evictBranchesOfParent(Company company) {
        Optional.ofNullable(company.getParent()).map(Company::getId)
                .or(() -> Optional.ofNullable(company.getParentId()))
                .ifPresent(hierarchyService::evictBranchIds);
    }

    private Optional<Company> resolveParent(Optional<UUID> requestedParentId) {
        return switch (TenantContext.require()) {
            case TenantScope.Global _ -> requestedParentId.map(this::requireTopLevelCompany);
            case TenantScope.Matrix matrix -> Optional
                    .of(requireOwnMatrix(requestedParentId, matrix.tenantId()));
            case TenantScope.Branch _ -> throw new TenantAccessDeniedException(
                    MSG_COMPANY_BRANCH_CREATION_FORBIDDEN);
        };
    }

    private Company requireTopLevelCompany(UUID parentPublicId) {
        return repository.findByPublicId(parentPublicId).filter(not(Company::isBranch))
                .orElseThrow(() -> new BadRequestException(MSG_COMPANY_INVALID_PARENT));
    }

    private static void requireUnchangedParent(Company company, Optional<UUID> requestedParentId) {
        UUID currentParentPublicId = Optional.ofNullable(company.getParent())
                .map(Company::getPublicId)
                .orElse(null);
        if (requestedParentId.filter(not(parentId -> parentId.equals(currentParentPublicId)))
                .isPresent())
            throw new BadRequestException(MSG_COMPANY_PARENT_IMMUTABLE);
    }

    private Company requireOwnMatrix(Optional<UUID> requestedParentId, Long matrixTenantId) {
        Company ownMatrix = repository.findById(matrixTenantId)
                .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));
        if (requestedParentId.filter(not(ownMatrix.getPublicId()::equals)).isPresent())
            throw new TenantAccessDeniedException(MSG_TENANT_ACTING_FORBIDDEN);
        return ownMatrix;
    }
}