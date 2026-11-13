package br.com.core.base.api.modules.auth.service;

import br.com.core.base.api.modules.auth.domain.AuthenticatedUser;
import br.com.core.base.api.modules.auth.domain.RefreshToken;
import br.com.core.base.api.modules.auth.dto.LoginRequest;
import br.com.core.base.api.modules.auth.dto.LoginResponse;
import br.com.core.base.api.modules.auth.factory.LoginResponseFactory;
import br.com.core.base.api.modules.setting.user.domain.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AccessTokenService accessTokenService;
    private final RefreshTokenService refreshTokenService;
    private final LoginResponseFactory loginResponseFactory;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public LoginResponse authenticate(LoginRequest request) {
        Authentication authentication = authenticateCredentials(request);
        AuthUser user = extractAuthenticatedUser(authentication);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
        String accessToken = accessTokenService.generateAccessToken(user);

        return loginResponseFactory.toLoginResponse(accessToken, refreshToken);
    }

    private Authentication authenticateCredentials(LoginRequest request) {
        UsernamePasswordAuthenticationToken authToken =
                UsernamePasswordAuthenticationToken.unauthenticated(
                        request.username(), request.password());

        return authenticationManager.authenticate(authToken);
    }

    private AuthUser extractAuthenticatedUser(Authentication authentication) {
        AuthenticatedUser authenticatedUser = (AuthenticatedUser) authentication.getPrincipal();

        return authenticatedUser.getUser();
    }
}
