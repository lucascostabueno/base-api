package br.com.core.base.api.modules.setting.company.dto;

import br.com.core.base.api.common.dto.IdentifiableDTO;
import java.util.UUID;

public record CompanyAddressResponse(
        UUID id,
        String zipCode,
        String address,
        String number,
        String complement,
        String neighborhood,
        String city,
        String state)
        implements IdentifiableDTO {}
