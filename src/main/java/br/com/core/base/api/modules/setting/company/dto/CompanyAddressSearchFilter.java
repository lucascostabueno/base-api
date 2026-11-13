package br.com.core.base.api.modules.setting.company.dto;

import br.com.core.base.api.common.dto.BaseFilter;
import java.util.UUID;

public record CompanyAddressSearchFilter(UUID id, String zipCode, String city, String state)
        implements BaseFilter {}
