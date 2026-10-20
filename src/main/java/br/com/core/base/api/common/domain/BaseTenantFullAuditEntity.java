package br.com.core.base.api.common.domain;

import br.com.core.base.api.common.multitenancy.TenantContext;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import org.hibernate.annotations.Filter;

import java.io.Serial;
import java.util.UUID;

import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_DENY_ALL_FILTER;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_FILTER;

@Getter
@MappedSuperclass
@Filter(name = TENANT_FILTER)
@Filter(name = TENANT_DENY_ALL_FILTER)
public abstract class BaseTenantFullAuditEntity extends BaseFullAuditEntity {

  @Serial
  private static final long serialVersionUID = 1L;

  @Column(name = "tenant_id", nullable = false, updatable = false)
  private UUID tenantId;

  public boolean belongsTo(UUID otherTenantId) {
    return tenantId != null && tenantId.equals(otherTenantId);
  }

  @PrePersist
  protected void assignTenant() {
    this.tenantId = TenantContext.requireWriteTenantId();
  }
}
