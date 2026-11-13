package br.com.core.base.api.config.security;

import static br.com.core.base.api.common.constant.SecurityConstants.DEFAULT_JWT_KEY_ID;
import static br.com.core.base.api.common.constant.SecurityConstants.ENCODING_ID_ARGON2;

import br.com.core.base.api.modules.auth.constant.AuthConstants;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

@Configuration
public class JwtConfig {

    @Value("${base.security.jwt.public-key}")
    private RSAPublicKey publicKey;

    @Value("${base.security.jwt.private-key}")
    private RSAPrivateKey privateKey;

    @Value("${base.security.jwt.access-token-ttl-minutes}")
    private long accessTokenTtlMinutes;

    @Value("${base.security.jwt.refresh-token-ttl-days}")
    private long refreshTokenTtlDays;

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(this.publicKey).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(AuthConstants.JWT_ISSUER));
        return decoder;
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        JWK jwk =
                new RSAKey.Builder(this.publicKey)
                        .privateKey(this.privateKey)
                        .keyID(DEFAULT_JWT_KEY_ID)
                        .build();
        JWKSource<SecurityContext> jwks = new ImmutableJWKSet<>(new JWKSet(jwk));
        return new NimbusJwtEncoder(jwks);
    }

    @Bean
    public TokenSettings tokenSettings() {
        return TokenSettings.builder()
                .accessTokenFormat(OAuth2TokenFormat.SELF_CONTAINED)
                .accessTokenTimeToLive(Duration.ofMinutes(accessTokenTtlMinutes))
                .refreshTokenTimeToLive(Duration.ofDays(refreshTokenTtlDays))
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        Argon2PasswordEncoder argon2 = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();

        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put(ENCODING_ID_ARGON2, argon2);

        DelegatingPasswordEncoder delegatingPasswordEncoder =
                new DelegatingPasswordEncoder(ENCODING_ID_ARGON2, encoders);

        delegatingPasswordEncoder.setDefaultPasswordEncoderForMatches(argon2);

        return delegatingPasswordEncoder;
    }
}
