package br.com.core.base.api.modules.setting.company.dto;

import br.com.core.base.api.common.dto.IdentifiableDTO;
import java.util.UUID;

public record CompanyResponse(
        UUID id,
        boolean isActive,
        String company,
        String corporateName,
        String cnpj,
        String observation,
        UUID parentId,
        CompanyAddressResponse address)
        implements IdentifiableDTO {}
