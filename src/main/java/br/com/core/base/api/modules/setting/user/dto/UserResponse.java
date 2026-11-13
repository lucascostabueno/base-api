package br.com.core.base.api.modules.setting.user.dto;

import br.com.core.base.api.common.dto.IdentifiableDTO;
import br.com.core.base.api.common.multitenancy.UserType;
import java.util.UUID;

public record UserResponse(UUID id, String username, UUID employeeId, UserType userType)
        implements IdentifiableDTO {}
