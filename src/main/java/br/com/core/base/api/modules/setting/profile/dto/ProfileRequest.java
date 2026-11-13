package br.com.core.base.api.modules.setting.profile.dto;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_REQUIRED_FIELD;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record ProfileRequest(
        @NotBlank(message = MSG_REQUIRED_FIELD) String name, Set<Long> permissionIds) {}
