package br.com.core.base.api.common.multitenancy;

import br.com.core.base.api.common.exception.TenantAccessDeniedException;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static br.com.core.base.api.common.constant.MessageConstants.*;

public sealed

interface TenantScope
permits TenantScope.Global,TenantScope.Matrix,TenantScope.Branch
{

  UUID tenantId();

  default UUID writeTenantId() {
    return tenantId();
  }

  default TenantAccessLevel accessLevel() {return switch(this){case Global _->TenantAccessLevel.ROOT;case Matrix _->TenantAccessLevel.MATRIX;case Branch _->TenantAccessLevel.BRANCH;};}

  default boolean canActOnOtherTenants() {
    return false;
  }

  default TenantScope actingAs(TenantNode target) {
    if (tenantId().equals(target.id())) {
      return this;
    }
    throw new TenantAccessDeniedException(MSG_TENANT_ACTING_FORBIDDEN);
  }

  static TenantScope of(UserType userType, UUID tenantId, Optional<UUID> parentTenantId) {
    Objects.requireNonNull(userType, MSG_TENANT_SCOPE_INCONSISTENT);
    Objects.requireNonNull(parentTenantId, MSG_TENANT_SCOPE_INCONSISTENT);

    return switch (userType.getAccessLevel()) {
      case ROOT -> new Global(tenantId, tenantId);
      case MATRIX -> parentTenantId.isEmpty() ? new Matrix(tenantId) : rejectInconsistentScope();
      case BRANCH -> parentTenantId.<TenantScope>map(parentId -> new Branch(tenantId, parentId))
          .orElseGet(TenantScope::rejectInconsistentScope);
    };
  }

  private static TenantScope rejectInconsistentScope() {
    throw new TenantAccessDeniedException(MSG_TENANT_SCOPE_INCONSISTENT);
  }

  record Global(UUID tenantId, UUID writeTenantId) implements TenantScope {
    public Global {
      Objects.requireNonNull(tenantId, MSG_TENANT_ID_REQUIRED);
      Objects.requireNonNull(writeTenantId, MSG_TENANT_ID_REQUIRED);
    }

  @Override
    public boolean canActOnOtherTenants() {
      return true;
    }

  @Override
    public TenantScope actingAs(TenantNode target) {
      return new Global(tenantId, target.id());
    }}

  record Matrix(UUID tenantId, UUID writeTenantId, Set<UUID> branchIds) implements TenantScope {
    public Matrix {
      Objects.requireNonNull(tenantId, MSG_TENANT_ID_REQUIRED);
      Objects.requireNonNull(writeTenantId, MSG_TENANT_ID_REQUIRED);
      branchIds = Set.copyOf(Objects.requireNonNull(branchIds, MSG_TENANT_ID_REQUIRED));
    }

    public Matrix(UUID tenantId) {
      this(tenantId, tenantId, Set.of());
    }

    public Matrix withBranches(Set<UUID> branchIds) {
      return new Matrix(tenantId, writeTenantId, branchIds);
    }

    public Set<UUID> visibleTenantIds() {
      return Stream.concat(Stream.of(tenantId), branchIds.stream())
          .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public boolean canActOnOtherTenants() {
      return true;
    }

    @Override
    public TenantScope actingAs(TenantNode target) {
      if (tenantId.equals(target.id()) || target.isChildOf(tenantId)) {
        return new Matrix(tenantId, target.id(), branchIds);
      }
      throw new TenantAccessDeniedException(MSG_TENANT_ACTING_FORBIDDEN);
    }
  }

  record Branch(UUID tenantId, UUID parentTenantId) implements TenantScope {
    public Branch {
      Objects.requireNonNull(tenantId, MSG_TENANT_ID_REQUIRED);
      Objects.requireNonNull(parentTenantId, MSG_TENANT_ID_REQUIRED);
      if (tenantId.equals(parentTenantId)) {
        throw new TenantAccessDeniedException(MSG_TENANT_SCOPE_INCONSISTENT);
      }
    }
  }
}
