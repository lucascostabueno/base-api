package br.com.core.base.api.common.multitenancy;

import java.util.Objects;
import java.util.Optional;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_TENANT_ID_REQUIRED;

public record TenantNode(Long id, Optional<Long> parentId) {
    public TenantNode {
        Objects.requireNonNull(id, MSG_TENANT_ID_REQUIRED);
        Objects.requireNonNull(parentId, MSG_TENANT_ID_REQUIRED);
    }

    public boolean isChildOf(Long tenantId) {
        return parentId.filter(tenantId::equals).isPresent();
    }
}
