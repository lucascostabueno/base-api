package br.com.core.base.api.common.constant;

import static br.com.core.base.api.modules.auth.constant.AuthConstants.*;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SecurityConstants {
    // Suffixes para permissões
    public static final String SUFFIX_VIEW = "_VIEW";
    public static final String SUFFIX_CREATE = "_CREATE";
    public static final String SUFFIX_UPDATE = "_UPDATE";
    public static final String SUFFIX_DELETE = "_DELETE";

    // Headers / Auth
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String TOKEN_PREFIX_BEARER = "Bearer ";
    public static final String SCHEME_BEARER = "bearer";
    public static final String SECURITY_SCHEME_NAME = "bearerAuth";
    public static final String BEARER_FORMAT = "JWT";

    // Multi-Tenancy: tenant de atuação (operador global: qualquer empresa; matriz: as próprias
    // filiais)
    public static final String HEADER_ACTING_TENANT = "X-Tenant-ID";

    // Bean do Spring MVC que traduz exceções lançadas fora do DispatcherServlet (filtros)
    public static final String HANDLER_EXCEPTION_RESOLVER_BEAN = "handlerExceptionResolver";

    // Key & Encoders
    public static final String DEFAULT_JWT_KEY_ID = "base-api-key";
    public static final String ENCODING_ID_ARGON2 = "argon2";

    // Endpoints Públicos
    public static final String[] PUBLIC_AUTH_ENDPOINTS = {
        AUTH_BASE_PATH + PATH_LOGIN, AUTH_BASE_PATH + PATH_REFRESH
    };

    public static final String[] PUBLIC_SWAGGER_ENDPOINTS = {
        "/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html"
    };

    // Segurança HTTP / Headers
    public static final String CSP_POLICY_DIRECTIVES = "default-src 'self'; frame-ancestors 'none'";
    public static final long HSTS_MAX_AGE_SECONDS = 31536000L;
    public static final boolean HSTS_INCLUDE_SUBDOMAINS = true;
}
