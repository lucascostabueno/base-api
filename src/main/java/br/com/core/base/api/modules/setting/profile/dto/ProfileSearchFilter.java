package br.com.core.base.api.modules.setting.profile.dto;

import br.com.core.base.api.common.dto.BaseFullAuditFilter;

import java.time.LocalDateTime;
import java.util.UUID;

public record ProfileSearchFilter(UUID id, String name, LocalDateTime createdAtFrom, LocalDateTime createdAtTo,
                                  LocalDateTime updatedAtFrom,
                                  LocalDateTime updatedAtTo) implements BaseFullAuditFilter {
}