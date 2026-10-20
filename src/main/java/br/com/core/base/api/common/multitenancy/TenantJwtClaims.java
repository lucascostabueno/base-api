package br.com.core.base.api.common.multitenancy;

import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;

import java.util.Optional;
import java.util.UUID;

import static br.com.core.base.api.common.constant.MessageConstants.*;
import static br.com.core.base.api.modules.auth.constant.AuthConstants.*;
import static java.util.function.Predicate.not;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TenantJwtClaims {

  public static JwtClaimsSet.Builder apply(JwtClaimsSet.Builder builder, UserType userType,
      UUID tenantId, Optional<UUID> parentTenantId) {
    TenantScope scope = TenantScope.of(userType, tenantId, parentTenantId);

    builder.claim(CLAIM_TENANT_ID, scope.tenantId().toString())
        .claim(CLAIM_USER_TYPE, userType.name())
        .claim(CLAIM_ACCESS_LEVEL, scope.accessLevel().name());
    parentTenantId
        .ifPresent(parentId -> builder.claim(CLAIM_PARENT_TENANT_ID, parentId.toString()));
    return builder;
  }

  public static TenantScope toScope(Jwt jwt) {
    UserType userType = UserType.valueOf(requiredClaim(jwt, CLAIM_USER_TYPE));
    UUID tenantId = UUID.fromString(requiredClaim(jwt, CLAIM_TENANT_ID));
    Optional<UUID> parentTenantId =
        optionalClaim(jwt, CLAIM_PARENT_TENANT_ID).map(UUID::fromString);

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
