package br.com.core.base.api.modules.setting.profile.dto;

import br.com.core.base.api.common.dto.IdentifiableDTO;

import java.util.UUID;

public record ProfileResponse(UUID id,String name) implements IdentifiableDTO<UUID>{}
