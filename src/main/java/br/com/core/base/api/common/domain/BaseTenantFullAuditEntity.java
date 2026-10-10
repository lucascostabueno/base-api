package br.com.core.base.api.common.domain;

import br.com.core.base.api.common.multitenancy.TenantContext;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import org.hibernate.annotations.TenantId;

@Getter
@MappedSuperclass
public abstract class BaseTenantFullAuditEntity extends BaseFullAuditEntity {

  @TenantId
  @Column(name = "tenant_id", nullable = false, updatable = false)
  private String tenantId;

  @PrePersist
  public void prePersistTenant() {
    this.tenantId = TenantContext.getTenantId();
  }
}
