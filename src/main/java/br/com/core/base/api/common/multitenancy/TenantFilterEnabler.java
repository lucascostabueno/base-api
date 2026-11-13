package br.com.core.base.api.common.multitenancy;

import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_DENY_ALL_FILTER;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_FILTER;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_IDS_PARAM;

import jakarta.persistence.EntityManager;
import java.util.Set;
import java.util.function.Consumer;
import org.hibernate.Session;

public final class TenantFilterEnabler implements Consumer<EntityManager> {

    @Override
    public void accept(EntityManager entityManager) {
        Session session = entityManager.unwrap(Session.class);
        TenantContext.current()
                .ifPresentOrElse(
                        scope -> enableFor(session, scope),
                        () -> session.enableFilter(TENANT_DENY_ALL_FILTER));
    }

    private static void enableFor(Session session, TenantScope scope) {
        switch (scope) {
            case TenantScope.Global _ -> {}
            case TenantScope.Matrix matrix -> restrictTo(session, matrix.visibleTenantIds());
            case TenantScope.Branch branch -> restrictTo(session, Set.of(branch.tenantId()));
        }
    }

    private static void restrictTo(Session session, Set<Long> tenantIds) {
        session.enableFilter(TENANT_FILTER)
                .setParameterList(TENANT_IDS_PARAM, tenantIds)
                .validate();
    }
}
