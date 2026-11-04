package br.com.core.base.api.modules.setting.company.dto;

import java.util.UUID;

public record CompanySearchFilter(
        UUID id,
        String company,
        String cnpj,
        Boolean isActive,
        UUID parentId) {
}
