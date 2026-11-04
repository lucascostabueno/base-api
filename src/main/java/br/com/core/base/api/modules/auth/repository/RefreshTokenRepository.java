package br.com.core.base.api.modules.auth.repository;

import br.com.core.base.api.modules.auth.domain.RefreshToken;
import br.com.core.base.api.modules.setting.user.domain.AuthUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

  Optional<RefreshToken> findByToken(String token);

  List<RefreshToken> findAllByUserAndRevokedFalse(AuthUser user);

  @Modifying
  @Query("DELETE FROM RefreshToken r WHERE r.expiresAt < :now OR r.revoked = true")
  void deleteByExpiresAtBeforeOrRevokedTrue(@Param("now") Instant now);
}
