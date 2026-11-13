package br.com.core.base.api.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import static br.com.core.base.api.common.constant.MessageConstants.*;

public record LoginRequest(
        @NotBlank(message = MSG_REQUIRED_FIELD) @Size(max = 255, message = MSG_MAX_SIZE_255) String username,
        @NotBlank(message = MSG_REQUIRED_FIELD) @Size(max = 128, message = MSG_MAX_SIZE_128) String password) {
}