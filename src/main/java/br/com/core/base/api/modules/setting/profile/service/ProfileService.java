package br.com.core.base.api.modules.setting.profile.service;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_PROFILE_NAME_ALREADY_EXISTS;
import static br.com.core.base.api.common.constant.MessageConstants.MSG_PROFILE_NOT_FOUND;
import static java.util.function.Predicate.not;

import br.com.core.base.api.common.exception.ResourceAlreadyExistsException;
import br.com.core.base.api.common.exception.ResourceNotFoundException;
import br.com.core.base.api.common.multitenancy.TenantCacheKeys;
import br.com.core.base.api.common.multitenancy.TenantContext;
import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.config.cache.CacheConstants;
import br.com.core.base.api.modules.setting.company.service.CompanyHierarchyService;
import br.com.core.base.api.modules.setting.profile.domain.Profile;
import br.com.core.base.api.modules.setting.profile.dto.ProfileRequest;
import br.com.core.base.api.modules.setting.profile.dto.ProfileResponse;
import br.com.core.base.api.modules.setting.profile.dto.ProfileSearchFilter;
import br.com.core.base.api.modules.setting.profile.mapper.ProfileMapper;
import br.com.core.base.api.modules.setting.profile.repository.ProfileRepository;
import br.com.core.base.api.modules.setting.profile.specification.ProfileSpecs;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ProfileService
        extends BaseService<
                Profile, ProfileRequest, ProfileSearchFilter, ProfileResponse, ProfileRepository> {

    private final PermissionService permissionService;
    private final CacheManager cacheManager;
    private final TenantCacheKeys tenantCacheKeys;
    private final CompanyHierarchyService companyHierarchyService;

    public ProfileService(
            ProfileRepository repository,
            ProfileMapper mapper,
            PermissionService permissionService,
            CacheManager cacheManager,
            TenantCacheKeys tenantCacheKeys,
            CompanyHierarchyService companyHierarchyService) {
        super(repository, mapper, ProfileSpecs::byFilter);
        this.permissionService = permissionService;
        this.cacheManager = cacheManager;
        this.tenantCacheKeys = tenantCacheKeys;
        this.companyHierarchyService = companyHierarchyService;
    }

    @Override
    @Cacheable(value = CacheConstants.PROFILES, key = CacheConstants.TENANT_SCOPED_ID_KEY)
    public ProfileResponse findById(UUID id) {
        return super.findById(id);
    }

    public Profile requireByPublicIdAndTenant(UUID publicId, Long tenantId) {
        return Optional.of(findEntityById(publicId))
                .filter(profile -> profile.belongsTo(tenantId))
                .orElseThrow(() -> new ResourceNotFoundException(MSG_PROFILE_NOT_FOUND));
    }

    @Override
    protected void validateCreate(ProfileRequest request) {
        Long tenantId = TenantContext.requireWriteTenantId();
        if (repository.existsByTenantIdAndNameIgnoreCase(tenantId, request.name())) {
            throw new ResourceAlreadyExistsException(MSG_PROFILE_NAME_ALREADY_EXISTS);
        }
    }

    @Override
    protected void validateUpdate(UUID id, ProfileRequest request, Profile entity) {
        if (repository.existsByTenantIdAndNameIgnoreCaseAndPublicIdNot(
                entity.getTenantId(), request.name(), id)) {
            throw new ResourceAlreadyExistsException(MSG_PROFILE_NAME_ALREADY_EXISTS);
        }
    }

    @Override
    protected void afterCreate(Profile entity, ProfileResponse response) {
        evictCaches(entity);
    }

    @Override
    protected void beforeCreate(ProfileRequest request, Profile entity) {
        assignPermissions(entity, request.permissionIds());
    }

    @Override
    protected void beforeUpdate(UUID id, ProfileRequest request, Profile entity) {
        assignPermissions(entity, request.permissionIds());
    }

    @Override
    protected void afterUpdate(Profile entity, ProfileResponse response) {
        evictCaches(entity);
    }

    @Override
    protected void beforeDelete(Profile entity) {
        evictCaches(entity);
    }

    private void evictCaches(Profile profile) {
        permissionService.evictPermissionsCache(profile.getId());

        Optional.ofNullable(cacheManager.getCache(CacheConstants.PROFILES))
                .ifPresent(
                        cache ->
                                tenantCacheKeys
                                        .visibleTo(
                                                profile.getTenantId(),
                                                companyHierarchyService.findParentId(
                                                        profile.getTenantId()),
                                                profile.getPublicId())
                                        .forEach(cache::evict));
    }

    private void assignPermissions(Profile entity, Set<Long> permissionIds) {
        entity.getPermissions().clear();

        Optional.ofNullable(permissionIds)
                .filter(not(Set::isEmpty))
                .map(permissionService::findAllByIds)
                .ifPresent(entity.getPermissions()::addAll);
    }
}
