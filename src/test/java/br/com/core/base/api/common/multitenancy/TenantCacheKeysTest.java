package br.com.core.base.api.common.multitenancy;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TenantCacheKeysTest {

  private static final UUID TENANT = UUID.randomUUID();
  private static final UUID PARENT = UUID.randomUUID();
  private static final UUID ID = UUID.randomUUID();

  private final TenantCacheKeys keys = new TenantCacheKeys();

  @Test
  void differentScopesProduceDifferentKeysForTheSameRecord() {
    String global = scoped(new TenantScope.Global(TENANT, TENANT));
    String matrix = scoped(new TenantScope.Matrix(PARENT));
    String branch = scoped(new TenantScope.Branch(TENANT, PARENT));

    assertThat(global).isNotEqualTo(matrix).isNotEqualTo(branch);
    assertThat(matrix).isNotEqualTo(branch);
  }

  @Test
  void evictionCoversEveryScopeThatCanSeeABranchRecord() {
    assertThat(keys.visibleTo(TENANT, Optional.of(PARENT), ID)).containsExactlyInAnyOrder(
        scoped(new TenantScope.Global(PARENT, PARENT)),
        scoped(new TenantScope.Branch(TENANT, PARENT)), scoped(new TenantScope.Matrix(PARENT)));
  }

  @Test
  void evictionOfTopLevelRecordCoversGlobalAndOwner() {
    assertThat(keys.visibleTo(TENANT, Optional.empty(), ID)).containsExactlyInAnyOrder(
        scoped(new TenantScope.Global(PARENT, PARENT)), scoped(new TenantScope.Matrix(TENANT)));
  }

  private String scoped(TenantScope scope) {
    return TenantContext.callWithin(scope, () -> keys.scoped(ID));
  }
}
