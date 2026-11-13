package br.com.core.base.api.common.multitenancy;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TenantDirectory {

    Optional<TenantNode> findVisible(UUID tenantPublicId);

    Set<Long> findBranchIds(Long matrixId);
}
