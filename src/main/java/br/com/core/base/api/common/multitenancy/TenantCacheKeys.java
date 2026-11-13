package br.com.core.base.api.common.multitenancy;

import static br.com.core.base.api.config.cache.CacheConstants.TENANT_CACHE_KEYS_BEAN;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component(TENANT_CACHE_KEYS_BEAN)
public class TenantCacheKeys {

    private static final String GLOBAL_SCOPE_KEY = "ROOT";
    private static final String KEY_SEPARATOR = ":";

    public String scoped(Object id) {
        return key(scopeKey(TenantContext.require()), id);
    }

    public List<String> visibleTo(
            Long ownerTenantId, Optional<Long> ownerParentTenantId, Object id) {
        return Stream.concat(
                        Stream.of(GLOBAL_SCOPE_KEY, ownerTenantId.toString()),
                        ownerParentTenantId.map(Object::toString).stream())
                .map(scopeKey -> key(scopeKey, id))
                .toList();
    }

    private static String scopeKey(TenantScope scope) {
        return switch (scope) {
            case TenantScope.Global _ -> GLOBAL_SCOPE_KEY;
            case TenantScope.Matrix matrix -> matrix.tenantId().toString();
            case TenantScope.Branch branch -> branch.tenantId().toString();
        };
    }

    private static String key(String scopeKey, Object id) {
        return scopeKey + KEY_SEPARATOR + id;
    }
}
