-- ============================================================================
-- V2: ÍNDICES ESTRATÉGICOS DE PERFORMANCE E MULTI-TENANCY (POSTGRESQL)
-- ============================================================================

-- 1. COMPANIES: filtros combinados em CompanySpecs (is_active, created_at, updated_at)
CREATE INDEX idx_companies_active_created_at
    ON companies (is_active, created_at DESC);

CREATE INDEX idx_companies_created_by
    ON companies (created_by)
    WHERE created_by IS NOT NULL;

-- 2. COMPANY_ADDRESSES: filtros em CompanyAddressSpecs (state, zip_code, city)
CREATE INDEX idx_company_addresses_state_city
    ON company_addresses (state, LOWER(city));

CREATE INDEX idx_company_addresses_zip_code
    ON company_addresses (zip_code);

-- 3. PROFILE_PERMISSIONS: FK reversa para deleção/junção por permission_id
CREATE INDEX idx_profile_permissions_permission_id
    ON profile_permissions (permission_id);

-- 4. PROFILES: busca case-insensitive por tenant e ordenação por data de criação
CREATE INDEX idx_profiles_tenant_lower_name
    ON profiles (tenant_id, LOWER(name));

CREATE INDEX idx_profiles_tenant_created_at
    ON profiles (tenant_id, created_at DESC);

-- 5. EMPLOYEES: filtros combinados por tenant + nome/email case-insensitive e ordenação
CREATE INDEX idx_employees_tenant_lower_name
    ON employees (tenant_id, LOWER(name));

CREATE INDEX idx_employees_tenant_lower_email
    ON employees (tenant_id, LOWER(email));

CREATE INDEX idx_employees_tenant_created_at
    ON employees (tenant_id, created_at DESC);

-- 6. USERS: FK profile_id (sem índice na V1) e filtros por tenant + username/created_at
CREATE INDEX idx_users_profile_id
    ON users (profile_id);

CREATE INDEX idx_users_tenant_lower_username
    ON users (tenant_id, LOWER(username));

CREATE INDEX idx_users_tenant_created_at
    ON users (tenant_id, created_at DESC);

-- 7. REFRESH_TOKENS: índices parciais para revogação rápida por usuário e expurgo (scheduler)
CREATE INDEX idx_refresh_tokens_user_active
    ON refresh_tokens (user_id)
    WHERE revoked = FALSE;

CREATE INDEX idx_refresh_tokens_expires_at_active
    ON refresh_tokens (expires_at)
    WHERE revoked = FALSE;