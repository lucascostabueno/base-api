package br.com.core.base.api.modules.registration.employee.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EmployeeConstants {

    // Rotas do Módulo
    public static final String EMPLOYEE_BASE_PATH = "/api/v1/employees";

    // Nome do Recurso para mensagens/logs
    public static final String RESOURCE_NAME = "EMPLOYEE";

    // Documentação OpenAPI / Swagger
    public static final String SWAGGER_TAG_NAME = "Funcionários";
    public static final String SWAGGER_TAG_DESCRIPTION =
            "Endpoints para gerenciamento de funcionários";
}
