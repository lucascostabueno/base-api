package br.com.core.base.api.modules.auth.dto;

import lombok.Builder;

@Builder
public record LoginResponse(String accessToken, Long expiresIn, String refreshToken) {}
