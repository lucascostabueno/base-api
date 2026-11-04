package br.com.core.base.api.modules.setting.profile.service;

import br.com.core.base.api.common.multitenancy.TenantCacheKeys;
import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.config.cache.CacheConstants;
import br.com.core.base.api.modules.setting.company.service.CompanyHierarchyService;
import br.com.core.base.api.modules.setting.profile.domain.Permission;
import br.com.core.base.api.modules.setting.profile.domain.Profile;
import br.com.core.base.api.modules.setting.profile.dto.ProfileRequest;
import br.com.core.base.api.modules.setting.profile.dto.ProfileResponse;
import br.com.core.base.api.modules.setting.profile.dto.ProfileSearchFilter;
import br.com.core.base.api.modules.setting.profile.mapper.ProfileMapper;
import br.com.core.base.api.modules.setting.profile.repository.ProfileRepository;
import br.com.core.base.api.modules.setting.profile.specification.ProfileSpecs;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ProfileService extends
        BaseService<Profile, ProfileRequest, ProfileSearchFilter, ProfileResponse, ProfileRepository> {

    private final PermissionService permissionService;
    private final CacheManager cacheManager;
    private final TenantCacheKeys tenantCacheKeys;
    private final CompanyHierarchyService companyHierarchyService;

    public ProfileService(ProfileRepository repository, ProfileMapper mapper,
                          PermissionService permissionService, CacheManager cacheManager,
                          TenantCacheKeys tenantCacheKeys, CompanyHierarchyService companyHierarchyService) {
        super(repository, mapper);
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

    @Override
    protected Specification<Profile> buildSpecification(ProfileSearchFilter filter) {
        return ProfileSpecs.byFilter(filter);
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
                .ifPresent(cache -> tenantCacheKeys
                        .visibleTo(profile.getTenantId(),
                                companyHierarchyService.findParentId(profile.getTenantId()), profile.getPublicId())
                        .forEach(cache::evict));
    }

    private void assignPermissions(Profile entity, Set<Long> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            if (entity.getPermissions() != null)
                entity.getPermissions().clear();
            return;
        }
        List<Permission> permissions = permissionService.findAllByIds(permissionIds);
        entity.setPermissions(new HashSet<>(permissions));
    }
}
