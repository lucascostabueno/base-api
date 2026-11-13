package br.com.core.base.api.modules.auth.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AuthConstants {

    // Rotas do Módulo
    public static final String AUTH_BASE_PATH = "/api/v1/auth";
    public static final String PATH_LOGIN = "/login";
    public static final String PATH_REFRESH = "/refresh";
    public static final String PATH_LOGOUT = "/logout";

    // Documentação OpenAPI / Swagger
    public static final String SWAGGER_TAG_NAME = "Autenticação";
    public static final String SWAGGER_TAG_DESCRIPTION =
            "Endpoints para autenticação de usuários, renovação de token e encerramento de sessão";

    // Configurações de JWT / Claims
    public static final String JWT_ISSUER = "base-api";
    public static final String CLAIM_USERNAME = "username";
    public static final String CLAIM_USER_ID = "user_id";
    public static final String CLAIM_EMAIL = "email";
    public static final String CLAIM_TENANT_ID = "tenant_id";
    public static final String CLAIM_PARENT_TENANT_ID = "parent_tenant_id";
    public static final String CLAIM_USER_TYPE = "user_type";
    public static final String CLAIM_ACCESS_LEVEL = "access_level";
    public static final String CLAIM_PROFILE_ID = "profile_id";

    // Configurações de Criptografia / Hash de Token
    public static final String HASH_ALGORITHM = "SHA-256";
    public static final String MSG_HASH_ALGORITHM_NOT_FOUND =
            "Algoritmo " + HASH_ALGORITHM + " não está disponível";
}
