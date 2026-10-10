package br.com.core.base.api.modules.setting.profile.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.profile.domain.Permission;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface PermissionRepository extends BaseRepository<Permission, UUID> {

  List<Permission> findAllByIds(Set<UUID> ids);

  @Query("SELECT p.name FROM Profile prof JOIN prof.permissions p WHERE prof.id = :profileId")
  List<String> findNamesByProfileId(@Param("profileId") UUID profileId);
}
