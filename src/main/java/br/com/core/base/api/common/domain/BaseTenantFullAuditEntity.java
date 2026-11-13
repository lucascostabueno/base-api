package br.com.core.base.api.common.domain;

import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.DENY_ALL_CONDITION;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_CONDITION;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_DENY_ALL_FILTER;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_FILTER;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_IDS_PARAM;

import br.com.core.base.api.common.multitenancy.TenantContext;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import java.io.Serial;
import lombok.Getter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

@Getter
@MappedSuperclass
@FilterDef(
        name = TENANT_FILTER,
        defaultCondition = TENANT_CONDITION,
        applyToLoadByKey = true,
        parameters = @ParamDef(name = TENANT_IDS_PARAM, type = Long.class))
@FilterDef(
        name = TENANT_DENY_ALL_FILTER,
        defaultCondition = DENY_ALL_CONDITION,
        applyToLoadByKey = true)
@Filter(name = TENANT_FILTER)
@Filter(name = TENANT_DENY_ALL_FILTER)
public abstract class BaseTenantFullAuditEntity extends BaseFullAuditEntity {

    @Serial private static final long serialVersionUID = 1L;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private Long tenantId;

    public boolean belongsTo(Long otherTenantId) {
        return tenantId != null && tenantId.equals(otherTenantId);
    }

    @PrePersist
    protected void assignTenant() {
        this.tenantId = TenantContext.requireWriteTenantId();
    }
}
