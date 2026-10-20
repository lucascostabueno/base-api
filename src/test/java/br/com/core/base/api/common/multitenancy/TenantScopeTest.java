package br.com.core.base.api.common.multitenancy;

import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TenantScopeTest {

  private static final UUID TENANT = UUID.randomUUID();
  private static final UUID PARENT = UUID.randomUUID();
  private static final UUID OTHER = UUID.randomUUID();

  @Test
  void globalOperatorResolvesToGlobalScopeWritingToHomeTenant() {
    TenantScope scope = TenantScope.of(UserType.GLOBAL_OPERATOR, TENANT, Optional.empty());

    assertThat(scope).isInstanceOf(TenantScope.Global.class);
    assertThat(scope.accessLevel()).isEqualTo(TenantAccessLevel.ROOT);
    assertThat(scope.writeTenantId()).isEqualTo(TENANT);
  }

  @Test
  void matrixAndStandaloneUsersResolveToMatrixScope() {
    assertThat(TenantScope.of(UserType.MATRIX_ADMIN, TENANT, Optional.empty()))
        .isEqualTo(new TenantScope.Matrix(TENANT));
    assertThat(TenantScope.of(UserType.STANDALONE_USER, TENANT, Optional.empty()))
        .isEqualTo(new TenantScope.Matrix(TENANT));
  }

  @Test
  void branchOperatorResolvesToBranchScope() {
    TenantScope scope = TenantScope.of(UserType.BRANCH_OPERATOR, TENANT, Optional.of(PARENT));

    assertThat(scope).isEqualTo(new TenantScope.Branch(TENANT, PARENT));
    assertThat(scope.accessLevel()).isEqualTo(TenantAccessLevel.BRANCH);
  }

  @Test
  void matrixUserLinkedToBranchCompanyIsRejected() {
    assertThatThrownBy(() -> TenantScope.of(UserType.MATRIX_ADMIN, TENANT, Optional.of(PARENT)))
        .isInstanceOf(TenantAccessDeniedException.class);
  }

  @Test
  void branchUserLinkedToTopLevelCompanyIsRejected() {
    assertThatThrownBy(() -> TenantScope.of(UserType.BRANCH_OPERATOR, TENANT, Optional.empty()))
        .isInstanceOf(TenantAccessDeniedException.class);
  }

  @Test
  void branchCannotBeItsOwnParent() {
    assertThatThrownBy(() -> new TenantScope.Branch(TENANT, TENANT))
        .isInstanceOf(TenantAccessDeniedException.class);
  }

  @Test
  void globalScopeCanActAsAnyTenant() {
    TenantScope global = TenantScope.of(UserType.GLOBAL_OPERATOR, TENANT, Optional.empty());

    TenantScope acting = global.actingAs(new TenantNode(OTHER, Optional.empty()));

    assertThat(acting.writeTenantId()).isEqualTo(OTHER);
    assertThat(acting.tenantId()).isEqualTo(TENANT);
  }

  @Test
  void matrixCanActAsItsOwnBranchKeepingHierarchyReads() {
    TenantScope acting =
        new TenantScope.Matrix(TENANT).actingAs(new TenantNode(OTHER, Optional.of(TENANT)));

    assertThat(acting).isEqualTo(new TenantScope.Matrix(TENANT, OTHER, Set.of()));
    assertThat(acting.tenantId()).isEqualTo(TENANT);
    assertThat(acting.writeTenantId()).isEqualTo(OTHER);
  }

  @Test
  void matrixCannotActOutsideItsHierarchy() {
    TenantScope matrix = new TenantScope.Matrix(TENANT);

    assertThatThrownBy(() -> matrix.actingAs(new TenantNode(OTHER, Optional.empty())))
        .isInstanceOf(TenantAccessDeniedException.class);
    assertThatThrownBy(() -> matrix.actingAs(new TenantNode(OTHER, Optional.of(PARENT))))
        .isInstanceOf(TenantAccessDeniedException.class);
  }

  @Test
  void branchCannotActAsAnotherTenant() {
    TenantScope branch = new TenantScope.Branch(TENANT, PARENT);

    assertThat(branch.canActOnOtherTenants()).isFalse();
    assertThatThrownBy(() -> branch.actingAs(new TenantNode(PARENT, Optional.empty())))
        .isInstanceOf(TenantAccessDeniedException.class);
  }

  @Test
  void scopeActingAsItselfKeepsTheSameScope() {
    TenantScope matrix = new TenantScope.Matrix(TENANT);
    TenantScope branch = new TenantScope.Branch(TENANT, PARENT);

    assertThat(matrix.actingAs(new TenantNode(TENANT, Optional.empty()))).isEqualTo(matrix);
    assertThat(branch.actingAs(new TenantNode(TENANT, Optional.of(PARENT)))).isSameAs(branch);
  }
}
