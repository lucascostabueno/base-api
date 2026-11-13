package br.com.core.base.api.modules.setting.profile.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.profile.domain.Profile;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProfileRepository extends BaseRepository<Profile, Long> {

    boolean existsByTenantIdAndNameIgnoreCase(Long tenantId, String name);

    boolean existsByTenantIdAndNameIgnoreCaseAndPublicIdNot(Long tenantId, String name, UUID publicId);
}