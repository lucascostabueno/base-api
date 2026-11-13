package br.com.core.base.api.modules.registration.employee.dto;

import br.com.core.base.api.common.dto.BaseFullAuditFilter;
import java.time.LocalDateTime;
import java.util.UUID;

public record EmployeeSearchFilter(
        UUID id,
        String name,
        String cpf,
        String email,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo,
        LocalDateTime updatedAtFrom,
        LocalDateTime updatedAtTo)
        implements BaseFullAuditFilter {}
