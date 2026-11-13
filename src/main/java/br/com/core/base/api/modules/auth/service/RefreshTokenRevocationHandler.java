package br.com.core.base.api.modules.auth.service;

import static br.com.core.base.api.config.async.AsyncConstants.ASYNC_EXECUTOR_BEAN;

import br.com.core.base.api.modules.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RefreshTokenRevocationHandler {

    private final RefreshTokenRepository refreshTokenRepository;

    @Async(ASYNC_EXECUTOR_BEAN)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeAllUserTokensAsync(Long userId) {
        refreshTokenRepository.revokeAllActiveByUserId(userId);
    }
}
