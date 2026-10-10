package br.com.core.base.api.modules.setting.company.dto;

import java.util.UUID;

public record CompanyAddressSearchFilter(UUID id,String zipCode,String city,String state){}
