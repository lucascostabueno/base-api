package br.com.core.base.api.modules.setting.user.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UserConstants {

    // Rotas do Módulo
    public static final String USER_BASE_PATH = "/api/v1/users";

    // Nome do Recurso para mensagens/logs
    public static final String RESOURCE_NAME = "USER";

    // Documentação OpenAPI / Swagger
    public static final String SWAGGER_TAG_NAME = "Usuários";
    public static final String SWAGGER_TAG_DESCRIPTION =
            "Endpoints para gerenciamento de usuários do sistema";
}
