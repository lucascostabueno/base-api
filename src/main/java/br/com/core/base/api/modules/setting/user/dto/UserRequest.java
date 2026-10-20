package br.com.core.base.api.modules.setting.user.dto;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_REQUIRED_FIELD;

import br.com.core.base.api.common.multitenancy.UserType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UserRequest(@NotBlank(message=MSG_REQUIRED_FIELD)String username,

@NotBlank(message=MSG_REQUIRED_FIELD)String password,

@NotNull(message=MSG_REQUIRED_FIELD)UUID profile,

@NotNull(message=MSG_REQUIRED_FIELD)UUID employeeId,

@NotNull(message=MSG_REQUIRED_FIELD)UserType userType){}
