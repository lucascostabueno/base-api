package br.com.core.base.api.modules.setting.profile.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Set;
import java.util.UUID;

import static br.com.core.base.api.common.constant.MessageConstants.*;

public record ProfileRequest(
    @NotBlank(message = MSG_REQUIRED_FIELD)
    String name,

    Set<UUID> permissionIds
){}
