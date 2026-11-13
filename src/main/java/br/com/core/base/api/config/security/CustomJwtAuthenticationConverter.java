package br.com.core.base.api.config.security;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_TENANT_CLAIMS_INVALID;
import static br.com.core.base.api.modules.auth.constant.AuthConstants.CLAIM_PROFILE_ID;

import br.com.core.base.api.modules.setting.profile.service.PermissionService;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final PermissionService permissionService;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Long profileId = parseProfileId(jwt);
        List<String> permissionNames = permissionService.findNamesByProfileId(profileId);

        List<SimpleGrantedAuthority> authorities =
                permissionNames.stream().map(SimpleGrantedAuthority::new).toList();

        return new JwtAuthenticationToken(jwt, authorities);
    }

    private static Long parseProfileId(Jwt jwt) {
        try {
            return Optional.ofNullable(jwt.getClaimAsString(CLAIM_PROFILE_ID))
                    .map(Long::valueOf)
                    .orElseThrow(() -> new InvalidBearerTokenException(MSG_TENANT_CLAIMS_INVALID));
        } catch (NumberFormatException ex) {
            throw new InvalidBearerTokenException(MSG_TENANT_CLAIMS_INVALID, ex);
        }
    }
}
