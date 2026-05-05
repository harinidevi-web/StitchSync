-- ═══════════════════════════════════════════
-- USERS
-- ═══════════════════════════════════════════
CREATE TABLE users (
                       id            BIGSERIAL       PRIMARY KEY,
                       name          VARCHAR(100)    NOT NULL,
                       email         VARCHAR(150)    NOT NULL,
                       phone         VARCHAR(20),
                       password_hash VARCHAR(255)    NOT NULL,
                       role          VARCHAR(20)     NOT NULL DEFAULT 'CUSTOMER',
                       is_active     BOOLEAN         NOT NULL DEFAULT TRUE,
                       created_at    TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
                       updated_at    TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

                       CONSTRAINT uq_users_email   UNIQUE (email),
                       CONSTRAINT uq_users_phone   UNIQUE (phone),
                       CONSTRAINT chk_users_role   CHECK  (role IN ('CUSTOMER','TAILOR','ADMIN'))
);

CREATE INDEX idx_users_email  ON users(email);
CREATE INDEX idx_users_role   ON users(role);

-- ═══════════════════════════════════════════
-- REFRESH TOKENS
-- ═══════════════════════════════════════════
CREATE TABLE refresh_tokens (
                                id         BIGSERIAL    PRIMARY KEY,
                                user_id    BIGINT       NOT NULL,
                                token      VARCHAR(500) NOT NULL,
                                expires_at TIMESTAMPTZ  NOT NULL,
                                revoked    BOOLEAN      NOT NULL DEFAULT FALSE,
                                created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

                                CONSTRAINT fk_refresh_user
                                    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                                CONSTRAINT uq_refresh_token UNIQUE (token)
);

CREATE INDEX idx_refresh_token   ON refresh_tokens(token);
CREATE INDEX idx_refresh_user_id ON refresh_tokens(user_id);