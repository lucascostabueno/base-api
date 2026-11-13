package br.com.core.base.api.modules.auth.repository;

import br.com.core.base.api.modules.auth.domain.RefreshToken;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            "SELECT r FROM RefreshToken r "
                    + "JOIN FETCH r.user u "
                    + "LEFT JOIN FETCH u.company "
                    + "JOIN FETCH u.profile "
                    + "WHERE r.token = :token")
    Optional<RefreshToken> findByToken(@Param("token") String token);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
            "UPDATE RefreshToken r SET r.revoked = true WHERE r.user.id = :userId AND r.revoked ="
                    + " false")
    void revokeAllActiveByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM RefreshToken r WHERE r.expiresAt < :now OR r.revoked = true")
    void deleteByExpiresAtBeforeOrRevokedTrue(@Param("now") Instant now);
}
