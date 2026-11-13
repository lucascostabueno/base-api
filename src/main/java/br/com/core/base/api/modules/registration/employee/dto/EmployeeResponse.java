package br.com.core.base.api.modules.registration.employee.dto;

import br.com.core.base.api.common.dto.IdentifiableDTO;
import java.util.UUID;

public record EmployeeResponse(UUID id, String name, String cpf, String email)
        implements IdentifiableDTO {}
