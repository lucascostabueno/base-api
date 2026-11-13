package br.com.core.base.api.config.cache;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CacheConstants {

    public static final String PERMISSIONS_BY_PROFILE = "permissions_by_profile";
    public static final String PROFILES = "profiles";
    public static final String COMPANIES = "companies";
    public static final String TENANT_BRANCHES = "tenant_branches";
    public static final String TENANT_NODES = "tenant_nodes";
    public static final String TENANT_ACCESS_LEVEL = "tenant_access_level";

    // Chaves segregadas por escopo de tenant (evita vazamento entre empresas via cache)
    public static final String TENANT_CACHE_KEYS_BEAN = "tenantCacheKeys";
    public static final String TENANT_SCOPED_ID_KEY = "@" + TENANT_CACHE_KEYS_BEAN + ".scoped(#id)";
    public static final String TENANT_SCOPED_PUBLIC_ID_KEY =
            "@" + TENANT_CACHE_KEYS_BEAN + ".scoped(#tenantPublicId)";
}
