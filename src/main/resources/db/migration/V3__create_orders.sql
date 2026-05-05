-- ═══════════════════════════════════════════
-- ORDERS
-- ═══════════════════════════════════════════
CREATE TABLE orders (
                        id                     BIGSERIAL      PRIMARY KEY,
                        order_number           VARCHAR(20)    NOT NULL,
                        customer_id            BIGINT         NOT NULL,
                        service_id             BIGINT         NOT NULL,
                        measurement_id         BIGINT,
                        assigned_tailor_id     BIGINT,
                        quantity               INTEGER        NOT NULL DEFAULT 1,
                        base_amount            NUMERIC(10,2)  NOT NULL,
                        customization_amount   NUMERIC(10,2)  NOT NULL DEFAULT 0,
                        total_amount           NUMERIC(10,2)  NOT NULL,
                        status                 VARCHAR(30)    NOT NULL DEFAULT 'PLACED',
                        payment_status         VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
                        expected_delivery      DATE,
                        special_instructions   TEXT,
                        version                BIGINT         NOT NULL DEFAULT 0,
                        created_at             TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
                        updated_at             TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

                        CONSTRAINT uq_order_number UNIQUE (order_number),
                        CONSTRAINT fk_orders_customer
                            FOREIGN KEY (customer_id) REFERENCES users(id),
                        CONSTRAINT fk_orders_service
                            FOREIGN KEY (service_id) REFERENCES services(id),
                        CONSTRAINT fk_orders_measurement
                            FOREIGN KEY (measurement_id) REFERENCES measurements(id),
                        CONSTRAINT fk_orders_tailor
                            FOREIGN KEY (assigned_tailor_id) REFERENCES users(id),
                        CONSTRAINT chk_orders_status CHECK (status IN (
                                                                       'PLACED','CONFIRMED','IN_PROGRESS','READY','DELIVERED','CANCELLED'
                            )),
                        CONSTRAINT chk_orders_payment_status CHECK (
                            payment_status IN ('PENDING','PAID','REFUNDED')
                            ),
                        CONSTRAINT chk_orders_quantity   CHECK (quantity > 0),
                        CONSTRAINT chk_orders_amounts    CHECK (total_amount > 0)
);

CREATE INDEX idx_orders_customer       ON orders(customer_id);
CREATE INDEX idx_orders_tailor         ON orders(assigned_tailor_id);
CREATE INDEX idx_orders_status         ON orders(status);
CREATE INDEX idx_orders_payment_status ON orders(payment_status);
CREATE INDEX idx_orders_created_at     ON orders(created_at DESC);

-- ═══════════════════════════════════════════
-- ORDER CUSTOMIZATIONS (join table)
-- ═══════════════════════════════════════════
CREATE TABLE order_customizations (
                                      id               BIGSERIAL      PRIMARY KEY,
                                      order_id         BIGINT         NOT NULL,
                                      customization_id BIGINT         NOT NULL,
                                      name             VARCHAR(150)   NOT NULL,
                                      price            NUMERIC(10,2)  NOT NULL,

                                      CONSTRAINT fk_oc_order
                                          FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                                      CONSTRAINT fk_oc_customization
                                          FOREIGN KEY (customization_id) REFERENCES customizations(id)
);

CREATE INDEX idx_oc_order ON order_customizations(order_id);

-- ═══════════════════════════════════════════
-- ORDER STATUS HISTORY (audit trail)
-- ═══════════════════════════════════════════
CREATE TABLE order_status_history (
                                      id          BIGSERIAL   PRIMARY KEY,
                                      order_id    BIGINT      NOT NULL,
                                      from_status VARCHAR(30),
                                      to_status   VARCHAR(30) NOT NULL,
                                      changed_by  BIGINT      NOT NULL,
                                      notes       TEXT,
                                      changed_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                      CONSTRAINT fk_osh_order
                                          FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
                                      CONSTRAINT fk_osh_user
                                          FOREIGN KEY (changed_by) REFERENCES users(id)
);

CREATE INDEX idx_osh_order ON order_status_history(order_id);