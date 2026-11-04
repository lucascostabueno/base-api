package br.com.core.base.api.modules.auth.service;

import br.com.core.base.api.modules.auth.domain.RefreshToken;
import br.com.core.base.api.modules.auth.dto.LoginResponse;
import br.com.core.base.api.modules.auth.dto.LogoutRequest;
import br.com.core.base.api.modules.auth.dto.RefreshTokenRequest;
import br.com.core.base.api.modules.auth.factory.LoginResponseFactory;
import br.com.core.base.api.modules.auth.repository.RefreshTokenRepository;
import br.com.core.base.api.modules.setting.user.domain.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static br.com.core.base.api.common.constant.MessageConstants.*;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

  private final RefreshTokenRepository refreshTokenRepository;
  private final TokenSettings tokenSettings;
  private final AccessTokenService accessTokenService;
  private final LoginResponseFactory loginResponseFactory;

  public RefreshToken createRefreshToken(AuthUser user) {
    Instant expiresAt = Instant.now().plus(tokenSettings.getRefreshTokenTimeToLive());
    RefreshToken refreshToken = new RefreshToken(user, expiresAt);
    return refreshTokenRepository.save(refreshToken);
  }

  @Transactional
  public LoginResponse refresh(RefreshTokenRequest request) {
    RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
        .orElseThrow(() -> new BadCredentialsException(MSG_INVALID_REFRESH_TOKEN));

    validateRefreshToken(refreshToken);

    refreshToken.revoke();

    RefreshToken newRefreshToken = createRefreshToken(refreshToken.getUser());
    String accessToken = accessTokenService.generateAccessToken(refreshToken.getUser());

    return loginResponseFactory.toLoginResponse(accessToken, newRefreshToken);
  }

  private void validateRefreshToken(RefreshToken refreshToken) {
    if (Boolean.TRUE.equals(refreshToken.getRevoked())) {
      revokeAllUserTokens(refreshToken.getUser());
      throw new BadCredentialsException(MSG_INVALID_REFRESH_TOKEN);
    }

    if (refreshToken.isExpired()) {
      throw new CredentialsExpiredException(MSG_EXPIRED_REFRESH_TOKEN);
    }
  }

  public void revokeAllUserTokens(AuthUser user) {
    List<RefreshToken> activeTokens = refreshTokenRepository.findAllByUserAndRevokedFalse(user);
    activeTokens.forEach(RefreshToken::revoke);
  }

  @Transactional
  public void logout(LogoutRequest request) {
    RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
        .orElseThrow(() -> new BadCredentialsException(MSG_INVALID_REFRESH_TOKEN));

    JwtAuthenticationToken authentication =
        (JwtAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();

    UUID authenticatedUserId = UUID.fromString(authentication.getToken().getSubject());

      if (!refreshToken.getUser().getPublicId().equals(authenticatedUserId)) {
          throw new AccessDeniedException(MSG_ACCESS_DENIED);
      }

      refreshToken.revoke();
  }
}
