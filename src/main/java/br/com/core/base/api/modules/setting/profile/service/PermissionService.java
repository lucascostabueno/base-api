package br.com.core.base.api.modules.setting.profile.service;

import br.com.core.base.api.config.cache.CacheConstants;
import br.com.core.base.api.modules.setting.profile.domain.Permission;
import br.com.core.base.api.modules.setting.profile.repository.PermissionRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PermissionService {
    private final PermissionRepository repository;

    @Transactional(readOnly = true)
    public List<Permission> findAllByIds(Set<Long> ids) {
        return Optional.ofNullable(ids)
                .filter(set -> !set.isEmpty())
                .map(repository::findAllByIds)
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    @Cacheable(
            value = CacheConstants.PERMISSIONS_BY_PROFILE,
            key = "#profileId",
            unless = "#result.isEmpty()")
    public List<String> findNamesByProfileId(Long profileId) {
        return Optional.ofNullable(profileId)
                .map(repository::findNamesByProfileId)
                .orElse(List.of());
    }

    @CacheEvict(value = CacheConstants.PERMISSIONS_BY_PROFILE, key = "#profileId")
    public void evictPermissionsCache(Long profileId) {}
}
