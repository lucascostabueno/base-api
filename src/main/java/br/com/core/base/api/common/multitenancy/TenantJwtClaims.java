package br.com.core.base.api.common.multitenancy;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_TENANT_CLAIMS_INVALID;
import static br.com.core.base.api.common.constant.MessageConstants.MSG_TENANT_SCOPE_INCONSISTENT;
import static br.com.core.base.api.modules.auth.constant.AuthConstants.*;
import static java.util.function.Predicate.not;

import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TenantJwtClaims {

    public static JwtClaimsSet.Builder apply(
            JwtClaimsSet.Builder builder,
            UserType userType,
            Long tenantId,
            Optional<Long> parentTenantId) {
        TenantScope scope = TenantScope.of(userType, tenantId, parentTenantId);

        builder.claim(CLAIM_TENANT_ID, scope.tenantId().toString())
                .claim(CLAIM_USER_TYPE, userType.name())
                .claim(CLAIM_ACCESS_LEVEL, scope.accessLevel().name());
        parentTenantId.ifPresent(
                parentId -> builder.claim(CLAIM_PARENT_TENANT_ID, parentId.toString()));
        return builder;
    }

    public static TenantScope toScope(Jwt jwt) {
        UserType userType = UserType.valueOf(requiredClaim(jwt, CLAIM_USER_TYPE));
        Long tenantId = Long.valueOf(requiredClaim(jwt, CLAIM_TENANT_ID));
        Optional<Long> parentTenantId =
                optionalClaim(jwt, CLAIM_PARENT_TENANT_ID).map(Long::valueOf);

        TenantScope scope = TenantScope.of(userType, tenantId, parentTenantId);

        if (!scope.accessLevel().name().equals(requiredClaim(jwt, CLAIM_ACCESS_LEVEL))) {
            throw new TenantAccessDeniedException(MSG_TENANT_SCOPE_INCONSISTENT);
        }
        return scope;
    }

    private static String requiredClaim(Jwt jwt, String claimName) {
        return optionalClaim(jwt, claimName)
                .orElseThrow(() -> new TenantAccessDeniedException(MSG_TENANT_CLAIMS_INVALID));
    }

    private static Optional<String> optionalClaim(Jwt jwt, String claimName) {
        return Optional.ofNullable(jwt.getClaimAsString(claimName)).filter(not(String::isBlank));
    }
}
