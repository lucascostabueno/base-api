package br.com.core.base.api.common.multitenancy;

import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static br.com.core.base.api.modules.auth.constant.AuthConstants.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TenantJwtClaimsTest {

  private static final UUID TENANT = UUID.randomUUID();
  private static final UUID PARENT = UUID.randomUUID();

  @Test
  void branchClaimsRoundTripToBranchScope() {
    Map<String, Object> claims = issue(UserType.BRANCH_OPERATOR, TENANT, Optional.of(PARENT));

    assertThat(claims).containsEntry(CLAIM_TENANT_ID, TENANT.toString())
        .containsEntry(CLAIM_PARENT_TENANT_ID, PARENT.toString())
        .containsEntry(CLAIM_USER_TYPE, UserType.BRANCH_OPERATOR.name())
        .containsEntry(CLAIM_ACCESS_LEVEL, TenantAccessLevel.BRANCH.name());
    assertThat(TenantJwtClaims.toScope(jwt(claims)))
        .isEqualTo(new TenantScope.Branch(TENANT, PARENT));
  }

  @Test
  void topLevelClaimsOmitParentTenant() {
    Map<String, Object> claims = issue(UserType.STANDALONE_USER, TENANT, Optional.empty());

    assertThat(claims).doesNotContainKey(CLAIM_PARENT_TENANT_ID);
    assertThat(TenantJwtClaims.toScope(jwt(claims))).isEqualTo(new TenantScope.Matrix(TENANT));
  }

  @Test
  void inconsistentUserIsNotIssuedAToken() {
    assertThatThrownBy(() -> issue(UserType.BRANCH_OPERATOR, TENANT, Optional.empty()))
        .isInstanceOf(TenantAccessDeniedException.class);
  }

  @Test
  void accessLevelClaimMustMatchUserType() {
    Map<String, Object> claims =
        new HashMap<>(issue(UserType.BRANCH_OPERATOR, TENANT, Optional.of(PARENT)));
    claims.put(CLAIM_ACCESS_LEVEL, TenantAccessLevel.ROOT.name());

    assertThatThrownBy(() -> TenantJwtClaims.toScope(jwt(claims)))
        .isInstanceOf(TenantAccessDeniedException.class);
  }

  @Test
  void tokenWithoutTenantClaimsIsRejected() {
    assertThatThrownBy(() -> TenantJwtClaims.toScope(jwt(Map.of("sub", "user"))))
        .isInstanceOf(TenantAccessDeniedException.class);
  }

  @Test
  void malformedTenantIdIsRejected() {
    Map<String, Object> claims =
        new HashMap<>(issue(UserType.MATRIX_ADMIN, TENANT, Optional.empty()));
    claims.put(CLAIM_TENANT_ID, "not-a-uuid");

    assertThatThrownBy(() -> TenantJwtClaims.toScope(jwt(claims)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  static Map<String, Object> issue(UserType userType, UUID tenantId, Optional<UUID> parentId) {
    JwtClaimsSet.Builder builder = JwtClaimsSet.builder().subject("user");
    return TenantJwtClaims.apply(builder, userType, tenantId, parentId).build().getClaims();
  }

  static Jwt jwt(Map<String, Object> claims) {
    return Jwt.withTokenValue("token").header("alg", "RS256").issuedAt(Instant.now())
        .expiresAt(Instant.now().plusSeconds(60)).claims(map -> map.putAll(claims)).build();
  }
}
