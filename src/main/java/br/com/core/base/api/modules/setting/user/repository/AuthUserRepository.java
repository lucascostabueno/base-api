package br.com.core.base.api.modules.setting.user.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.user.domain.AuthUser;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AuthUserRepository extends BaseRepository<AuthUser, Long> {

    @Query(
            "SELECT u FROM AuthUser u "
                    + "LEFT JOIN FETCH u.company "
                    + "JOIN FETCH u.profile p "
                    + "LEFT JOIN FETCH p.permissions "
                    + "WHERE u.username = :username")
    Optional<AuthUser> findByUsernameWithCompany(@Param("username") String username);
}