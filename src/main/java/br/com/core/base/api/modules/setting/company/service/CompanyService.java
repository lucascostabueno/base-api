package br.com.core.base.api.modules.setting.company.service;

import static br.com.core.base.api.common.constant.MessageConstants.*;
import static java.util.function.Predicate.not;

import br.com.core.base.api.common.exception.BadRequestException;
import br.com.core.base.api.common.exception.ResourceAlreadyExistsException;
import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import br.com.core.base.api.common.multitenancy.TenantCacheKeys;
import br.com.core.base.api.common.multitenancy.TenantContext;
import br.com.core.base.api.common.multitenancy.TenantScope;
import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.config.cache.CacheConstants;
import br.com.core.base.api.modules.setting.company.domain.Company;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressRequest;
import br.com.core.base.api.modules.setting.company.dto.CompanyRequest;
import br.com.core.base.api.modules.setting.company.dto.CompanyResponse;
import br.com.core.base.api.modules.setting.company.dto.CompanySearchFilter;
import br.com.core.base.api.modules.setting.company.mapper.CompanyAddressMapper;
import br.com.core.base.api.modules.setting.company.mapper.CompanyMapper;
import br.com.core.base.api.modules.setting.company.repository.CompanyAddressRepository;
import br.com.core.base.api.modules.setting.company.repository.CompanyRepository;
import br.com.core.base.api.modules.setting.company.specification.CompanySpecs;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyService
        extends BaseService<
                Company, CompanyRequest, CompanySearchFilter, CompanyResponse, CompanyRepository> {

    private final CompanyAddressRepository addressRepository;
    private final CompanyMapper companyMapper;
    private final CompanyAddressMapper addressMapper;
    private final CompanyHierarchyService hierarchyService;
    private final CacheManager cacheManager;
    private final TenantCacheKeys tenantCacheKeys;

    public CompanyService(
            CompanyRepository repository,
            CompanyMapper mapper,
            CompanyAddressRepository addressRepository,
            CompanyAddressMapper addressMapper,
            CompanyHierarchyService hierarchyService,
            CacheManager cacheManager,
            TenantCacheKeys tenantCacheKeys) {
        super(repository, mapper, CompanySpecs::byFilter);
        this.addressRepository = addressRepository;
        this.companyMapper = mapper;
        this.addressMapper = addressMapper;
        this.hierarchyService = hierarchyService;
        this.cacheManager = cacheManager;
        this.tenantCacheKeys = tenantCacheKeys;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConstants.COMPANIES, key = CacheConstants.TENANT_SCOPED_ID_KEY)
    public CompanyResponse findById(UUID id) {
        return super.findById(id);
    }

    @Override
    protected void validateCreate(CompanyRequest request) {
        if (!(TenantContext.require() instanceof TenantScope.Global)) {
            throw new TenantAccessDeniedException(MSG_TENANT_ACTING_FORBIDDEN);
        }

        if (repository.existsByCnpj(request.cnpj())) {
            throw new ResourceAlreadyExistsException(MSG_CNPJ_ALREADY_EXISTS);
        }
    }

    @Override
    protected void beforeCreate(CompanyRequest request, Company entity) {
        entity.setParent(resolveParent(Optional.ofNullable(request.parentId())).orElse(null));
    }

    @Override
    protected void afterCreate(Company entity, CompanyResponse response) {
        evictCompanyCaches(entity);
    }

    @Override
    @Transactional
    public CompanyResponse create(CompanyRequest request) {
        validateCreate(request);

        Company savedCompany = createCompanyEntity(request);
        CompanyAddress savedAddress = createCompanyAddress(savedCompany, request.address());

        CompanyResponse response = companyMapper.toResponseWithAddress(savedCompany, savedAddress);
        afterCreate(savedCompany, response);
        return response;
    }

    private CompanyAddress createCompanyAddress(Company company, CompanyAddressRequest request) {
        return Optional.ofNullable(request)
                .map(req -> addressMapper.toEntity(req, company))
                .map(addressRepository::save)
                .orElse(null);
    }

    @Override
    protected void validateUpdate(UUID id, CompanyRequest request, Company entity) {
        requireUnchangedParent(entity, Optional.ofNullable(request.parentId()));

        if (repository.existsByCnpjAndPublicIdNot(request.cnpj(), id)) {
            throw new ResourceAlreadyExistsException(MSG_CNPJ_ALREADY_EXISTS);
        }
    }

    @Override
    protected void afterUpdate(Company entity, CompanyResponse response) {
        evictCompanyCaches(entity);
    }

    @Override
    @Transactional
    public CompanyResponse update(UUID id, CompanyRequest request) {
        Company company = findEntityById(id);
        validateUpdate(id, request, company);

        mapper.updateEntity(request, company);
        Company updatedCompany = repository.save(company);
        CompanyAddress updatedAddress = updateCompanyAddress(updatedCompany, request.address());

        CompanyResponse response =
                companyMapper.toResponseWithAddress(updatedCompany, updatedAddress);
        afterUpdate(updatedCompany, response);
        return response;
    }

    private Company createCompanyEntity(CompanyRequest request) {
        Company company = mapper.toEntity(request);
        beforeCreate(request, company);
        return repository.save(company);
    }

    private CompanyAddress updateCompanyAddress(Company company, CompanyAddressRequest request) {
        return Optional.ofNullable(request)
                .flatMap(
                        req ->
                                addressRepository
                                        .findByCompanyId(company.getId())
                                        .map(
                                                existing -> {
                                                    addressMapper.updateEntity(req, existing);
                                                    return addressRepository.save(existing);
                                                }))
                .orElse(null);
    }

    private void evictCompanyCaches(Company company) {
        Long parentId =
                Optional.ofNullable(company.getParent())
                        .map(Company::getId)
                        .or(() -> Optional.ofNullable(company.getParentId()))
                        .orElse(null);

        hierarchyService.evictHierarchyCaches(parentId, company.getId());

        Optional.ofNullable(cacheManager.getCache(CacheConstants.COMPANIES))
                .ifPresent(
                        cache ->
                                tenantCacheKeys
                                        .visibleTo(
                                                company.getId(),
                                                Optional.ofNullable(parentId),
                                                company.getPublicId())
                                        .forEach(cache::evict));
    }

    private Optional<Company> resolveParent(Optional<UUID> requestedParentId) {
        return requestedParentId.map(this::requireTopLevelCompany);
    }

    private Company requireTopLevelCompany(UUID parentPublicId) {
        return repository
                .findByPublicId(parentPublicId)
                .filter(not(Company::isBranch))
                .orElseThrow(() -> new BadRequestException(MSG_COMPANY_INVALID_PARENT));
    }

    private void requireUnchangedParent(Company company, Optional<UUID> requestedParentId) {
        Optional<UUID> currentParentPublicId =
                Optional.ofNullable(company.getParentId())
                        .flatMap(hierarchyService::findPublicIdById);
        if (!Objects.equals(currentParentPublicId, requestedParentId)) {
            throw new BadRequestException(MSG_COMPANY_PARENT_IMMUTABLE);
        }
    }
}
