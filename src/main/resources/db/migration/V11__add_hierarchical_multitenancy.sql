ALTER TABLE companies ADD COLUMN parent_id UUID;

ALTER TABLE companies
    ADD CONSTRAINT fk_companies_parent FOREIGN KEY (parent_id) REFERENCES companies (id) ON DELETE RESTRICT;

ALTER TABLE companies
    ADD CONSTRAINT ck_companies_parent_not_self CHECK (parent_id IS NULL OR parent_id <> id);

CREATE INDEX idx_companies_parent_id ON companies (parent_id) WHERE parent_id IS NOT NULL;

ALTER TABLE employees ALTER COLUMN tenant_id TYPE UUID USING tenant_id::uuid;
ALTER TABLE profiles ALTER COLUMN tenant_id TYPE UUID USING tenant_id::uuid;
ALTER TABLE users ALTER COLUMN tenant_id TYPE UUID USING tenant_id::uuid;

ALTER TABLE employees
    ADD CONSTRAINT fk_employees_tenant FOREIGN KEY (tenant_id) REFERENCES companies (id);
ALTER TABLE profiles
    ADD CONSTRAINT fk_profiles_tenant FOREIGN KEY (tenant_id) REFERENCES companies (id);
ALTER TABLE users
    ADD CONSTRAINT fk_users_tenant FOREIGN KEY (tenant_id) REFERENCES companies (id);

ALTER TABLE refresh_tokens DROP COLUMN tenant_id;

ALTER TABLE users ADD COLUMN user_type VARCHAR(30) NOT NULL DEFAULT 'STANDALONE_USER';
ALTER TABLE users ALTER COLUMN user_type DROP DEFAULT;

ALTER TABLE users
    ADD CONSTRAINT ck_users_user_type
        CHECK (user_type IN ('GLOBAL_OPERATOR', 'MATRIX_ADMIN', 'STANDALONE_USER', 'BRANCH_OPERATOR'));
