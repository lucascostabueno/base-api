package br.com.core.base.api.modules.setting.company.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CompanyConstants {

    // Rotas dos Módulos
    public static final String COMPANY_BASE_PATH = "/api/v1/companies";
    public static final String COMPANY_ADDRESS_BASE_PATH = "/api/v1/company-addresses";

    // Nomes de Recursos
    public static final String RESOURCE_COMPANY = "COMPANY";
    public static final String RESOURCE_COMPANY_ADDRESS = "COMPANY_ADDRESS";

    // Documentação OpenAPI / Swagger - Empresas
    public static final String COMPANY_TAG_NAME = "Empresas";
    public static final String COMPANY_TAG_DESCRIPTION = "Endpoints para gerenciamento de empresas";

    // Documentação OpenAPI / Swagger - Endereços de Empresas
    public static final String COMPANY_ADDRESS_TAG_NAME = "Endereços de Empresas";
    public static final String COMPANY_ADDRESS_TAG_DESCRIPTION =
            "Endpoints para visualização de endereços de empresas";
}
