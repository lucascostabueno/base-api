package br.com.core.base.api.modules.setting.profile.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProfileConstants {

    // Rotas do Módulo
    public static final String PROFILE_BASE_PATH = "/api/v1/profiles";

    // Nome do Recurso para mensagens/logs
    public static final String RESOURCE_NAME = "PROFILE";

    // Documentação OpenAPI / Swagger
    public static final String SWAGGER_TAG_NAME = "Perfis de Acesso";
    public static final String SWAGGER_TAG_DESCRIPTION =
            "Endpoints para gerenciamento de perfis de acesso de usuários e permissões";
}
