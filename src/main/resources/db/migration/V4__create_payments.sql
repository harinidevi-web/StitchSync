-- ═══════════════════════════════════════════
-- PAYMENTS
-- ═══════════════════════════════════════════
CREATE TABLE payments (
                          id                   BIGSERIAL      PRIMARY KEY,
                          order_id             BIGINT         NOT NULL,
                          razorpay_order_id    VARCHAR(100)   NOT NULL,
                          razorpay_payment_id  VARCHAR(100),
                          razorpay_signature   VARCHAR(500),
                          amount               NUMERIC(10,2)  NOT NULL,
                          currency             VARCHAR(10)    NOT NULL DEFAULT 'INR',
                          status               VARCHAR(20)    NOT NULL DEFAULT 'CREATED',
                          payment_method       VARCHAR(50),
                          failure_reason       TEXT,
                          idempotency_key      VARCHAR(100)   NOT NULL,
                          paid_at              TIMESTAMPTZ,
                          created_at           TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

                          CONSTRAINT uq_payments_order
                              UNIQUE (order_id),
                          CONSTRAINT uq_payments_razorpay_order
                              UNIQUE (razorpay_order_id),
                          CONSTRAINT uq_payments_razorpay_payment
                              UNIQUE (razorpay_payment_id),
                          CONSTRAINT uq_payments_idempotency
                              UNIQUE (idempotency_key),
                          CONSTRAINT fk_payments_order
                              FOREIGN KEY (order_id) REFERENCES orders(id),
                          CONSTRAINT chk_payments_status CHECK (
                              status IN ('CREATED','PAID','FAILED','REFUNDED')
                              ),
                          CONSTRAINT chk_payments_amount CHECK (amount > 0)
);

CREATE INDEX idx_payments_order           ON payments(order_id);
CREATE INDEX idx_payments_razorpay_order  ON payments(razorpay_order_id);
CREATE INDEX idx_payments_status          ON payments(status);

-- ═══════════════════════════════════════════
-- REFUNDS
-- ═══════════════════════════════════════════
CREATE TABLE refunds (
                         id                  BIGSERIAL      PRIMARY KEY,
                         payment_id          BIGINT         NOT NULL,
                         razorpay_refund_id  VARCHAR(100)   NOT NULL,
                         amount              NUMERIC(10,2)  NOT NULL,
                         reason              TEXT,
                         status              VARCHAR(20)    NOT NULL DEFAULT 'INITIATED',
                         created_at          TIMESTAMPTZ    NOT NULL DEFAULT NOW(),

                         CONSTRAINT uq_refunds_razorpay UNIQUE (razorpay_refund_id),
                         CONSTRAINT fk_refunds_payment
                             FOREIGN KEY (payment_id) REFERENCES payments(id),
                         CONSTRAINT chk_refunds_amount CHECK (amount > 0)
);