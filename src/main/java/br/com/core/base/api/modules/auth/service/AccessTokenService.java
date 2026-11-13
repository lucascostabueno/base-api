package br.com.core.base.api.modules.auth.service;

import static br.com.core.base.api.modules.auth.constant.AuthConstants.*;

import br.com.core.base.api.common.multitenancy.TenantJwtClaims;
import br.com.core.base.api.modules.setting.user.domain.AuthUser;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccessTokenService {

    private final JwtEncoder encoder;
    private final TokenSettings tokenSettings;

    public String generateAccessToken(AuthUser user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(tokenSettings.getAccessTokenTimeToLive());

        JwtClaimsSet.Builder claims =
                JwtClaimsSet.builder()
                        .issuer(JWT_ISSUER)
                        .issuedAt(now)
                        .expiresAt(expiresAt)
                        .subject(user.getPublicId().toString())
                        .claim(CLAIM_USER_ID, user.getId().toString())
                        .claim(CLAIM_USERNAME, user.getUsername())
                        .claim(CLAIM_PROFILE_ID, user.getProfile().getId().toString());

        TenantJwtClaims.apply(
                claims, user.getUserType(), user.getTenantId(), user.getParentTenantId());

        return encoder.encode(JwtEncoderParameters.from(claims.build())).getTokenValue();
    }
}
