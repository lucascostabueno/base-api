package br.com.core.base.api.modules.setting.company.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.company.domain.Company;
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
public interface CompanyRepository extends BaseRepository<Company, Long> {

    @Override
    @Query("SELECT c FROM Company c LEFT JOIN FETCH c.parent WHERE c.publicId = :publicId")
    Optional<Company> findByPublicId(UUID publicId);

    @Override
    @NonNull
    @EntityGraph(attributePaths = {"parent"})
    Page<Company> findAll(@Nullable Specification<Company> spec, @NonNull Pageable pageable);

    @Override
    @NonNull
    @EntityGraph(attributePaths = {"parent"})
    List<Company> findAll(@Nullable Specification<Company> spec);

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndPublicIdNot(String cnpj, UUID publicId);
}
