package br.com.core.base.api.common.multitenancy;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TenantDirectory {

  Optional<TenantNode> findVisible(UUID tenantId);

  Set<UUID> findBranchIds(UUID matrixId);
}
