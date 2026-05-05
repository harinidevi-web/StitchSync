-- ═══════════════════════════════════════════
-- CATEGORIES
-- ═══════════════════════════════════════════
CREATE TABLE categories (
                            id          BIGSERIAL    PRIMARY KEY,
                            name        VARCHAR(100) NOT NULL,
                            description TEXT,
                            is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
                            created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

                            CONSTRAINT uq_categories_name UNIQUE (name)
);

-- ═══════════════════════════════════════════
-- SERVICES
-- ═══════════════════════════════════════════
CREATE TABLE services (
                          id              BIGSERIAL       PRIMARY KEY,
                          category_id     BIGINT          NOT NULL,
                          name            VARCHAR(150)    NOT NULL,
                          description     TEXT,
                          base_price      NUMERIC(10,2)   NOT NULL,
                          estimated_days  INTEGER,
                          is_active       BOOLEAN         NOT NULL DEFAULT TRUE,
                          created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
                          updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

                          CONSTRAINT fk_services_category
                              FOREIGN KEY (category_id) REFERENCES categories(id),
                          CONSTRAINT chk_services_price
                              CHECK (base_price > 0),
                          CONSTRAINT chk_services_days
                              CHECK (estimated_days IS NULL OR estimated_days > 0)
);

CREATE INDEX idx_services_category ON services(category_id);
CREATE INDEX idx_services_active   ON services(is_active);

-- ═══════════════════════════════════════════
-- CUSTOMIZATIONS
-- ═══════════════════════════════════════════
CREATE TABLE customizations (
                                id               BIGSERIAL      PRIMARY KEY,
                                service_id       BIGINT         NOT NULL,
                                name             VARCHAR(150)   NOT NULL,
                                description      TEXT,
                                additional_price NUMERIC(10,2)  NOT NULL DEFAULT 0,
                                is_active        BOOLEAN        NOT NULL DEFAULT TRUE,

                                CONSTRAINT fk_customizations_service
                                    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE,
                                CONSTRAINT chk_customization_price
                                    CHECK (additional_price >= 0)
);

CREATE INDEX idx_customizations_service ON customizations(service_id);

-- ═══════════════════════════════════════════
-- MEASUREMENTS
-- ═══════════════════════════════════════════
CREATE TABLE measurements (
                              id               BIGSERIAL      PRIMARY KEY,
                              customer_id      BIGINT         NOT NULL,
                              label            VARCHAR(100),
                              measurement_type VARCHAR(20)    NOT NULL DEFAULT 'MANUAL',
                              chest            NUMERIC(5,2),
                              waist            NUMERIC(5,2),
                              hip              NUMERIC(5,2),
                              shoulder         NUMERIC(5,2),
                              sleeve_length    NUMERIC(5,2),
                              neck             NUMERIC(5,2),
                              full_length      NUMERIC(5,2),
                              custom_fields    JSONB,
                              notes            TEXT,
                              created_at       TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

                              CONSTRAINT fk_measurements_customer
                                  FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,
                              CONSTRAINT chk_measurement_type
                                  CHECK (measurement_type IN ('PRESET','MANUAL','SAMPLE_GARMENT'))
);

CREATE INDEX idx_measurements_customer ON measurements(customer_id);