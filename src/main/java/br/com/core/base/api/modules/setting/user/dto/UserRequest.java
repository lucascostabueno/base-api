package br.com.core.base.api.modules.setting.user.dto;

import static br.com.core.base.api.common.constant.MessageConstants.*;

import br.com.core.base.api.common.multitenancy.UserType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record UserRequest(
        @NotBlank(message = MSG_REQUIRED_FIELD) @Size(max = 255, message = MSG_MAX_SIZE_255)
                String username,
        @NotBlank(message = MSG_REQUIRED_FIELD)
                @Size(min = 8, max = 128, message = MSG_PASSWORD_SIZE)
                String password,
        @NotNull(message = MSG_REQUIRED_FIELD) UUID profile,
        @NotNull(message = MSG_REQUIRED_FIELD) UUID employeeId,
        @NotNull(message = MSG_REQUIRED_FIELD) UserType userType) {}
