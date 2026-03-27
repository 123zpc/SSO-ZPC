CREATE TABLE IF NOT EXISTS sso_users (
    id VARCHAR(64) NOT NULL PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    email VARCHAR(128) NOT NULL UNIQUE,
    password_hash VARCHAR(200) NOT NULL,
    display_name VARCHAR(128) NOT NULL,
    tenant_code VARCHAR(64) NOT NULL,
    enabled BOOLEAN NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    last_login_at TIMESTAMP(6) NULL
);

CREATE TABLE IF NOT EXISTS sso_user_roles (
    user_id VARCHAR(64) NOT NULL,
    role_name VARCHAR(64) NOT NULL,
    PRIMARY KEY (user_id, role_name),
    CONSTRAINT fk_sso_user_roles_user FOREIGN KEY (user_id) REFERENCES sso_users (id)
);

CREATE TABLE IF NOT EXISTS sso_clients (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    client_id VARCHAR(100) NOT NULL UNIQUE,
    client_secret_hash VARCHAR(200) NOT NULL,
    enabled BOOLEAN NOT NULL,
    created_at TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS sso_client_redirect_uris (
    client_pk BIGINT NOT NULL,
    redirect_uri VARCHAR(255) NOT NULL,
    PRIMARY KEY (client_pk, redirect_uri),
    CONSTRAINT fk_sso_client_redirect_uris_client FOREIGN KEY (client_pk) REFERENCES sso_clients (id)
);

CREATE TABLE IF NOT EXISTS sso_client_scopes (
    client_pk BIGINT NOT NULL,
    scope_name VARCHAR(80) NOT NULL,
    PRIMARY KEY (client_pk, scope_name),
    CONSTRAINT fk_sso_client_scopes_client FOREIGN KEY (client_pk) REFERENCES sso_clients (id)
);

CREATE TABLE IF NOT EXISTS sso_client_grant_types (
    client_pk BIGINT NOT NULL,
    grant_type VARCHAR(80) NOT NULL,
    PRIMARY KEY (client_pk, grant_type),
    CONSTRAINT fk_sso_client_grant_types_client FOREIGN KEY (client_pk) REFERENCES sso_clients (id)
);

CREATE TABLE IF NOT EXISTS authorization_codes (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(120) NOT NULL UNIQUE,
    client_id VARCHAR(100) NOT NULL,
    user_id VARCHAR(100) NOT NULL,
    redirect_uri VARCHAR(255) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    used BOOLEAN NOT NULL,
    created_at TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS authorization_code_scopes (
    code_pk BIGINT NOT NULL,
    scope_name VARCHAR(80) NOT NULL,
    PRIMARY KEY (code_pk, scope_name),
    CONSTRAINT fk_authorization_code_scopes_code FOREIGN KEY (code_pk) REFERENCES authorization_codes (id)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    token_id VARCHAR(120) NOT NULL UNIQUE,
    client_id VARCHAR(100) NOT NULL,
    user_id VARCHAR(100) NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    revoked BOOLEAN NOT NULL,
    created_at TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS refresh_token_scopes (
    refresh_pk BIGINT NOT NULL,
    scope_name VARCHAR(80) NOT NULL,
    PRIMARY KEY (refresh_pk, scope_name),
    CONSTRAINT fk_refresh_token_scopes_refresh FOREIGN KEY (refresh_pk) REFERENCES refresh_tokens (id)
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    event_type VARCHAR(80) NOT NULL,
    principal VARCHAR(100) NULL,
    client_id VARCHAR(100) NULL,
    source_ip VARCHAR(64) NULL,
    detail VARCHAR(1000) NULL,
    created_at TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS sso_signing_keys (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    key_id VARCHAR(80) NOT NULL UNIQUE,
    public_key_base64 VARCHAR(4096) NOT NULL,
    private_key_base64 VARCHAR(4096) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL
);

CREATE INDEX idx_authorization_codes_client_id ON authorization_codes (client_id);
CREATE INDEX idx_authorization_codes_expires_at ON authorization_codes (expires_at);
CREATE INDEX idx_refresh_tokens_client_id ON refresh_tokens (client_id);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens (expires_at);
CREATE INDEX idx_audit_logs_created_at ON audit_logs (created_at);
CREATE INDEX idx_audit_logs_event_type ON audit_logs (event_type);
