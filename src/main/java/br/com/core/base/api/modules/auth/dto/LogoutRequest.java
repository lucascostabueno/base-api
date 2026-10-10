package br.com.core.base.api.modules.auth.dto;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_REQUIRED_FIELD;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(
        @NotBlank(message = MSG_REQUIRED_FIELD)
        String refreshToken
) {}