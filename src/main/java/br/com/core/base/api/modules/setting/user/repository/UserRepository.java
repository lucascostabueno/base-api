package br.com.core.base.api.modules.setting.user.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.user.domain.User;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends BaseRepository<User, Long> {

    @Override
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.employee WHERE u.publicId = :publicId")
    Optional<User> findByPublicId(UUID publicId);

    @Override
    @NonNull
    @EntityGraph(attributePaths = {"employee"})
    Page<User> findAll(@Nullable Specification<User> spec, @NonNull Pageable pageable);

    @Override
    @NonNull
    @EntityGraph(attributePaths = {"employee"})
    List<User> findAll(@Nullable Specification<User> spec);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCaseAndPublicIdNot(String username, UUID publicId);

    boolean existsByEmployeePublicId(UUID employeePublicId);

    boolean existsByEmployeePublicIdAndPublicIdNot(UUID employeePublicId, UUID publicId);
}
