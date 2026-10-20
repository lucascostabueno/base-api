package br.com.core.base.api.common.multitenancy;

import jakarta.persistence.EntityManager;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.*;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class TenantFilterEnablerTest {

  private static final UUID TENANT = UUID.randomUUID();
  private static final UUID PARENT = UUID.randomUUID();
  private static final UUID BRANCH = UUID.randomUUID();

  private final TenantFilterEnabler enabler = new TenantFilterEnabler();
  private final EntityManager entityManager = mock(EntityManager.class);
  private final Session session = mock(Session.class);
  private final Filter filter = mock(Filter.class);

  @BeforeEach
  void setUp() {
    when(entityManager.unwrap(Session.class)).thenReturn(session);
    when(session.enableFilter(anyString())).thenReturn(filter);
    when(filter.setParameterList(anyString(), anyCollection())).thenReturn(filter);
  }

  @Test
  void sessionWithoutScopeDeniesAllTenantData() {
    enabler.accept(entityManager);

    verify(session).enableFilter(TENANT_DENY_ALL_FILTER);
    verifyNoMoreInteractions(session);
  }

  @Test
  void globalScopeEnablesNoFilter() {
    runWithin(new TenantScope.Global(TENANT, TENANT));

    verify(session, never()).enableFilter(anyString());
  }

  @Test
  void matrixScopeRestrictsToItselfAndItsBranches() {
    runWithin(new TenantScope.Matrix(TENANT).withBranches(Set.of(BRANCH)));

    verify(session).enableFilter(TENANT_FILTER);
    verify(filter).setParameterList(TENANT_IDS_PARAM, Set.of(TENANT, BRANCH));
    verify(session, never()).enableFilter(TENANT_DENY_ALL_FILTER);
  }

  @Test
  void branchScopeRestrictsToItselfOnly() {
    runWithin(new TenantScope.Branch(TENANT, PARENT));

    verify(session).enableFilter(TENANT_FILTER);
    verify(filter).setParameterList(TENANT_IDS_PARAM, Set.of(TENANT));
    verify(session, never()).enableFilter(TENANT_DENY_ALL_FILTER);
  }

  private void runWithin(TenantScope scope) {
    TenantContext.callWithin(scope, () -> {
      enabler.accept(entityManager);
      return null;
    });
  }
}
