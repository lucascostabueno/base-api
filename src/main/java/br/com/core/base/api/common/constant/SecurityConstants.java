package br.com.core.base.api.common.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import static br.com.core.base.api.modules.auth.constant.AuthConstants.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecurityConstants {
    // Suffixes para permissões
    public static final String SUFFIX_VIEW = "_VIEW";
    public static final String SUFFIX_CREATE = "_CREATE";
    public static final String SUFFIX_UPDATE = "_UPDATE";
    public static final String SUFFIX_DELETE = "_DELETE";

    // JWT Claims
    public static final String CLAIM_PROFILE_ID = "profile_id";
    public static final String CLAIM_USER_ID = "user_id";
    public static final String CLAIM_EMAIL = "email";

    // Headers / Auth
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String TOKEN_PREFIX_BEARER = "Bearer ";
    public static final String SCHEME_BEARER = "bearer";
    public static final String SECURITY_SCHEME_NAME = "bearerAuth";
    public static final String BEARER_FORMAT = "JWT";

    // Key & Encoders
    public static final String DEFAULT_JWT_KEY_ID = "base-api-key";
    public static final String ENCODING_ID_ARGON2 = "argon2";

    // Endpoints Públicos
    public static final String[] PUBLIC_AUTH_ENDPOINTS = {
            AUTH_BASE_PATH + PATH_LOGIN,
            AUTH_BASE_PATH + PATH_REFRESH
    };

    public static final String[] PUBLIC_SWAGGER_ENDPOINTS = {
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-ui.html"
    };
}