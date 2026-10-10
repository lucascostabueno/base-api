package br.com.core.base.api.modules.setting.user.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.user.domain.AuthUser;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthUserRepository extends BaseRepository<AuthUser, UUID> {
  Optional<AuthUser> findByUsername(String username);
}
