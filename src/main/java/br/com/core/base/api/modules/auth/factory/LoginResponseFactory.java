package br.com.core.base.api.modules.auth.factory;

import br.com.core.base.api.modules.auth.domain.RefreshToken;
import br.com.core.base.api.modules.auth.dto.LoginResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoginResponseFactory {

    private final TokenSettings tokenSettings;

    public LoginResponse toLoginResponse(String accessToken, RefreshToken refreshToken) {
        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getRawToken())
                .expiresIn(tokenSettings.getAccessTokenTimeToLive().toSeconds())
                .build();
    }
}
