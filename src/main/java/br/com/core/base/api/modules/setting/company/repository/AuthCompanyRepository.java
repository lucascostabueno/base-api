package br.com.core.base.api.modules.setting.company.repository;

import br.com.core.base.api.modules.setting.company.domain.AuthCompany;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface AuthCompanyRepository extends Repository<AuthCompany, Long> {

    @Query("SELECT c.id FROM AuthCompany c WHERE c.parentId = :parentId")
    Set<Long> findBranchIdsByParentId(@Param("parentId") Long parentId);

    @Query("SELECT c.publicId FROM AuthCompany c WHERE c.id = :id")
    Optional<UUID> findPublicIdById(@Param("id") Long id);
}