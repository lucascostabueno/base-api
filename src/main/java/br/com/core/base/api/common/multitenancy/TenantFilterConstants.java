package br.com.core.base.api.common.multitenancy;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TenantFilterConstants {

    public static final String TENANT_FILTER = "tenantFilter";
    public static final String TENANT_DENY_ALL_FILTER = "tenantDenyAllFilter";

    public static final String TENANT_IDS_PARAM = "tenantIds";
    private static final String IN_VISIBLE_TENANTS = " IN (:" + TENANT_IDS_PARAM + ")";

    // Padrão: entidades com coluna tenant_id (BaseTenantFullAuditEntity)
    public static final String TENANT_CONDITION = "tenant_id" + IN_VISIBLE_TENANTS;

    // Tabela companies: a própria empresa é o tenant
    public static final String COMPANY_CONDITION = "id" + IN_VISIBLE_TENANTS;

    // Tabela company_addresses: isolada pela empresa proprietária
    public static final String COMPANY_ADDRESS_CONDITION = "company_id" + IN_VISIBLE_TENANTS;

    // Fail-closed: sessão aberta sem contexto de tenant não enxerga nenhum dado isolado
    public static final String DENY_ALL_CONDITION = "1 = 0";
}
