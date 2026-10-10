package br.com.core.base.api.common.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MessageConstants {

    // Global / System
    public static final String MSG_BAD_CREDENTIALS = "Credenciais inválidas. Verifique seu usuário e senha.";
    public static final String MSG_VALIDATION_ERROR = "Um ou mais campos estão inválidos. Faça a correção e tente novamente.";
    public static final String MSG_UNEXPECTED_ERROR = "Ocorreu um erro interno inesperado no sistema. Entre em contato com o suporte.";
    public static final String MSG_RESOURCE_NOT_FOUND = "Registro não encontrado para o ID informado.";
    public static final String MSG_ACCESS_DENIED = "Você não tem permissão para realizar esta operação.";

    // Cache / Infraestrutura (Logs)
    public static final String LOG_CACHE_GET_ERROR = "Falha ao recuperar a chave '{}' do cache '{}'. Redirecionando para o banco de dados.";
    public static final String LOG_CACHE_PUT_ERROR = "Falha ao salvar a chave '{}' no cache '{}'.";
    public static final String LOG_CACHE_EVICT_ERROR = "Falha ao remover a chave '{}' do cache '{}'.";
    public static final String LOG_CACHE_CLEAR_ERROR = "Falha ao limpar o cache '{}'.";

    // OpenAPI / Swagger
    public static final String OPENAPI_DESCRIPTION = "API Base do Sistema";
    public static final String OPENAPI_SECURITY_DESCRIPTION = "Informe o token JWT gerado no endpoint de login.";

    // Validações Genéricas de Campos
    public static final String MSG_REQUIRED_FIELD = "Campo de preenchimento obrigatório.";
    public static final String MSG_INVALID_EMAIL = "O e-mail informado é inválido.";
    public static final String MSG_INVALID_CPF = "O CPF informado é inválido.";
    public static final String MSG_INVALID_CNPJ = "O CNPJ informado é inválido.";

    // Validações de Tamanho
    public static final String MSG_MAX_SIZE_10 = "O campo deve ter no máximo 10 caracteres.";
    public static final String MSG_MAX_SIZE_100 = "O campo deve ter no máximo 100 caracteres.";
    public static final String MSG_EXACT_SIZE_2 = "O campo deve conter exatamente 2 caracteres.";

    // Autenticação e Sessão
    public static final String MSG_INVALID_REFRESH_TOKEN = "Refresh token inválido ou revogado.";
    public static final String MSG_EXPIRED_REFRESH_TOKEN = "Sessão expirada. Faça login novamente.";

    // Conflitos de Duplicidade (Regra de Negócio)
    public static final String MSG_CPF_ALREADY_EXISTS = "Já existe um registro cadastrado com este CPF.";
    public static final String MSG_EMAIL_ALREADY_EXISTS = "Já existe um registro cadastrado com este e-mail.";
    public static final String MSG_CNPJ_ALREADY_EXISTS = "Já existe um registro cadastrado com este CNPJ.";

    // Específicos de Domínio (Usar apenas quando a regra for muito particular)
    public static final String MSG_ADDRESS_REQUIRED = "Os dados de endereço são obrigatórios.";
    public static final String MSG_PROFILE_NOT_FOUND = "Perfil de acesso não encontrado.";
    public static final String MSG_EMPLOYEE_NOT_FOUND = "Funcionário não encontrado.";
}