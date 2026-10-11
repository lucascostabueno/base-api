package br.com.core.base.api.modules.setting.profile.service;

import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.config.cache.CacheConstants;
import br.com.core.base.api.modules.setting.profile.domain.Permission;
import br.com.core.base.api.modules.setting.profile.domain.Profile;
import br.com.core.base.api.modules.setting.profile.dto.ProfileRequest;
import br.com.core.base.api.modules.setting.profile.dto.ProfileResponse;
import br.com.core.base.api.modules.setting.profile.dto.ProfileSearchFilter;
import br.com.core.base.api.modules.setting.profile.mapper.ProfileMapper;
import br.com.core.base.api.modules.setting.profile.repository.ProfileRepository;
import br.com.core.base.api.modules.setting.profile.specification.ProfileSpecs;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ProfileService extends
    BaseService<Profile, UUID, ProfileRequest, ProfileSearchFilter, ProfileResponse, ProfileRepository> {

  private final PermissionService permissionService;

  public ProfileService(ProfileRepository repository, ProfileMapper mapper,
      PermissionService permissionService) {
    super(repository, mapper);
    this.permissionService = permissionService;
  }

  @Override
  @Cacheable(value = CacheConstants.PROFILES, key = "#id")
  public ProfileResponse findById(UUID id) {
    return super.findById(id);
  }

  @Override
  @CachePut(value = CacheConstants.PROFILES, key = "#id")
  public ProfileResponse update(UUID id, ProfileRequest request) {
    return super.update(id, request);
  }

  @Override
  @CacheEvict(value = CacheConstants.PROFILES, key = "#id")
  public void delete(UUID id) {
    super.delete(id);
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
    permissionService.evictPermissionsCache(entity.getId());
  }

  @Override
  protected void afterDelete(UUID id) {
    permissionService.evictPermissionsCache(id);
  }

  private void assignPermissions(Profile entity, Set<UUID> permissionIds) {
    if (permissionIds == null || permissionIds.isEmpty()) {
      if (entity.getPermissions() != null)
        entity.getPermissions().clear();
      return;
    }
    List<Permission> permissions = permissionService.findAllByIds(permissionIds);
    entity.setPermissions(new HashSet<>(permissions));
  }
}
