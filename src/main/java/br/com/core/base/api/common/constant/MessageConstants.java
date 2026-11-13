package br.com.core.base.api.common.constant;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MessageConstants {

    // Global / System
    public static final String MSG_BAD_CREDENTIALS =
            "Credenciais inválidas. Verifique seu usuário e senha.";
    public static final String MSG_VALIDATION_ERROR =
            "Um ou mais campos estão inválidos. Faça a correção e tente novamente.";
    public static final String MSG_UNEXPECTED_ERROR =
            "Ocorreu um erro interno inesperado no sistema. Entre em contato com o suporte.";
    public static final String MSG_RESOURCE_NOT_FOUND =
            "Registro não encontrado para o ID informado.";
    public static final String MSG_ACCESS_DENIED =
            "Você não tem permissão para realizar esta operação.";

    // Cache / Infraestrutura (Logs)
    public static final String LOG_CACHE_GET_ERROR =
            "Falha ao recuperar a chave '{}' do cache '{}'. Redirecionando para o banco de dados.";
    public static final String LOG_CACHE_PUT_ERROR = "Falha ao salvar a chave '{}' no cache '{}'.";
    public static final String LOG_CACHE_EVICT_ERROR =
            "Falha ao remover a chave '{}' do cache '{}'.";
    public static final String LOG_CACHE_CLEAR_ERROR = "Falha ao limpar o cache '{}'.";

    // OpenAPI / Swagger
    public static final String OPENAPI_DESCRIPTION = "API Base do Sistema";
    public static final String OPENAPI_SECURITY_DESCRIPTION =
            "Informe o token JWT gerado no endpoint de login.";

    // Validações Genéricas de Campos
    public static final String MSG_REQUIRED_FIELD = "Campo de preenchimento obrigatório.";
    public static final String MSG_INVALID_EMAIL = "O e-mail informado é inválido.";
    public static final String MSG_INVALID_CPF = "O CPF informado é inválido.";
    public static final String MSG_INVALID_CNPJ = "O CNPJ informado é inválido.";

    // Validações de Tamanho
    public static final String MSG_MAX_SIZE_10 = "O campo deve ter no máximo 10 caracteres.";
    public static final String MSG_MAX_SIZE_100 = "O campo deve ter no máximo 100 caracteres.";
    public static final String MSG_MAX_SIZE_128 = "O campo deve ter no máximo 128 caracteres.";
    public static final String MSG_MAX_SIZE_255 = "O campo deve ter no máximo 255 caracteres.";
    public static final String MSG_EXACT_SIZE_2 = "O campo deve conter exatamente 2 caracteres.";
    public static final String MSG_PASSWORD_SIZE = "A senha deve conter entre 8 e 128 caracteres.";

    // Autenticação e Sessão
    public static final String MSG_INVALID_REFRESH_TOKEN = "Refresh token inválido ou revogado.";
    public static final String MSG_EXPIRED_REFRESH_TOKEN = "Sessão expirada. Faça login novamente.";

    // Conflitos de Duplicidade (Regra de Negócio)
    public static final String MSG_CPF_ALREADY_EXISTS =
            "Já existe um registro cadastrado com este CPF.";
    public static final String MSG_EMAIL_ALREADY_EXISTS =
            "Já existe um registro cadastrado com este e-mail.";
    public static final String MSG_CNPJ_ALREADY_EXISTS =
            "Já existe um registro cadastrado com este CNPJ.";
    public static final String MSG_USERNAME_ALREADY_EXISTS =
            "Já existe um usuário cadastrado com este nome de usuário.";
    public static final String MSG_PROFILE_NAME_ALREADY_EXISTS =
            "Já existe um perfil cadastrado com este nome.";
    public static final String MSG_USER_EMPLOYEE_ALREADY_LINKED =
            "Este funcionário já possui um usuário vinculado.";

    // Específicos de Domínio
    public static final String MSG_ADDRESS_REQUIRED = "Os dados de endereço são obrigatórios.";
    public static final String MSG_PROFILE_NOT_FOUND = "Perfil de acesso não encontrado.";
    public static final String MSG_EMPLOYEE_NOT_FOUND = "Funcionário não encontrado.";
    public static final String MSG_USER_SELF_DELETE_FORBIDDEN =
            "Não é permitido excluir o próprio usuário autenticado.";

    // Multi-Tenancy / Hierarquia Organizacional
    public static final String MSG_TENANT_ID_REQUIRED = "O identificador da empresa é obrigatório.";
    public static final String MSG_TENANT_CONTEXT_REQUIRED =
            "Contexto de empresa não identificado para a operação solicitada.";
    public static final String MSG_TENANT_SCOPE_INCONSISTENT =
            "O tipo de usuário é incompatível com a posição da empresa na hierarquia"
                    + " organizacional.";
    public static final String MSG_TENANT_CLAIMS_INVALID =
            "Token de acesso sem informações válidas de empresa. Faça login novamente.";
    public static final String MSG_TENANT_ACTING_FORBIDDEN =
            "Você não tem permissão para operar no contexto da empresa informada.";
    public static final String MSG_TENANT_HEADER_INVALID =
            "O identificador de empresa informado no cabeçalho X-Tenant-ID é inválido.";
    public static final String MSG_TENANT_ACTING_NOT_FOUND =
            "A empresa informada no cabeçalho X-Tenant-ID não foi encontrada no seu escopo de"
                    + " acesso.";
    public static final String MSG_USER_TYPE_NOT_ALLOWED =
            "Você não tem permissão para atribuir este tipo de usuário nesta empresa.";
    public static final String MSG_GLOBAL_USER_PROTECTED =
            "Somente operadores globais podem alterar ou excluir outros operadores globais.";
    public static final String MSG_COMPANY_BRANCH_CREATION_FORBIDDEN =
            "Filiais não podem cadastrar outras empresas.";
    public static final String MSG_COMPANY_INVALID_PARENT =
            "A matriz informada é inválida. Uma filial não pode possuir filiais.";
    public static final String MSG_COMPANY_PARENT_IMMUTABLE =
            "Não é permitido alterar a matriz de uma empresa já cadastrada.";
    public static final String MSG_COMPANY_SELF_DELETE_FORBIDDEN =
            "Não é permitido excluir a empresa do próprio contexto de acesso.";

    // Segurança (Logs)
    public static final String LOG_ACCESS_DENIED = "Acesso negado: {}";
}
