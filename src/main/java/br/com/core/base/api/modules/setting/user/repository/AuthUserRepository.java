package br.com.core.base.api.modules.setting.user.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.user.domain.AuthUser;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthUserRepository extends BaseRepository<AuthUser, Long> {

    @Query("SELECT u FROM AuthUser u LEFT JOIN FETCH u.company WHERE u.username = :username")
    Optional<AuthUser> findByUsernameWithCompany(String username);
}
