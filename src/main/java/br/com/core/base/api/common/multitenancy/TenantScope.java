package br.com.core.base.api.common.multitenancy;

import static br.com.core.base.api.common.constant.MessageConstants.*;

import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public sealed interface TenantScope
        permits TenantScope.Global, TenantScope.Matrix, TenantScope.Branch {

    Long tenantId();

    default Long writeTenantId() {
        return tenantId();
    }

    default TenantAccessLevel accessLevel() {
        return switch (this) {
            case Global _ -> TenantAccessLevel.ROOT;
            case Matrix _ -> TenantAccessLevel.MATRIX;
            case Branch _ -> TenantAccessLevel.BRANCH;
        };
    }

    default boolean canActOnOtherTenants() {
        return false;
    }

    default TenantScope actingAs(TenantNode target) {
        if (tenantId().equals(target.id())) {
            return this;
        }
        throw new TenantAccessDeniedException(MSG_TENANT_ACTING_FORBIDDEN);
    }

    static TenantScope of(UserType userType, Long tenantId, Optional<Long> parentTenantId) {
        Objects.requireNonNull(userType, MSG_TENANT_SCOPE_INCONSISTENT);
        Objects.requireNonNull(parentTenantId, MSG_TENANT_SCOPE_INCONSISTENT);

        return switch (userType.getAccessLevel()) {
            case ROOT -> new Global(tenantId, tenantId);
            case MATRIX ->
                    parentTenantId.isEmpty() ? new Matrix(tenantId) : rejectInconsistentScope();
            case BRANCH ->
                    parentTenantId
                            .<TenantScope>map(parentId -> new Branch(tenantId, parentId))
                            .orElseGet(TenantScope::rejectInconsistentScope);
        };
    }

    private static TenantScope rejectInconsistentScope() {
        throw new TenantAccessDeniedException(MSG_TENANT_SCOPE_INCONSISTENT);
    }

    record Global(Long tenantId, Long writeTenantId) implements TenantScope {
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
        }
    }

    record Matrix(Long tenantId, Long writeTenantId, Set<Long> branchIds) implements TenantScope {
        public Matrix {
            Objects.requireNonNull(tenantId, MSG_TENANT_ID_REQUIRED);
            Objects.requireNonNull(writeTenantId, MSG_TENANT_ID_REQUIRED);
            branchIds = Set.copyOf(Objects.requireNonNull(branchIds, MSG_TENANT_ID_REQUIRED));
        }

        public Matrix(Long tenantId) {
            this(tenantId, tenantId, Set.of());
        }

        public Matrix withBranches(Set<Long> branchIds) {
            return new Matrix(tenantId, writeTenantId, branchIds);
        }

        public Set<Long> visibleTenantIds() {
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

    record Branch(Long tenantId, Long parentTenantId) implements TenantScope {
        public Branch {
            Objects.requireNonNull(tenantId, MSG_TENANT_ID_REQUIRED);
            Objects.requireNonNull(parentTenantId, MSG_TENANT_ID_REQUIRED);
            if (tenantId.equals(parentTenantId)) {
                throw new TenantAccessDeniedException(MSG_TENANT_SCOPE_INCONSISTENT);
            }
        }
    }
}
