package br.com.core.base.api.modules.setting.company.dto;

import br.com.core.base.api.common.dto.BaseFullAuditFilter;
import java.time.LocalDateTime;
import java.util.UUID;

public record CompanySearchFilter(
        UUID id,
        String company,
        String cnpj,
        Boolean isActive,
        UUID parentId,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo,
        LocalDateTime updatedAtFrom,
        LocalDateTime updatedAtTo)
        implements BaseFullAuditFilter {}
