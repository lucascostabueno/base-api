package br.com.core.base.api.modules.setting.user.dto;

import br.com.core.base.api.common.dto.BaseFullAuditFilter;
import java.time.LocalDateTime;
import java.util.UUID;

public record UserSearchFilter(
        UUID id,
        String username,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo,
        LocalDateTime updatedAtFrom,
        LocalDateTime updatedAtTo)
        implements BaseFullAuditFilter {}
