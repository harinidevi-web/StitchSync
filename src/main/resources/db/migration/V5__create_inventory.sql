-- ═══════════════════════════════════════════
-- INVENTORY ITEMS
-- ═══════════════════════════════════════════
CREATE TABLE inventory_items (
                                 id                  BIGSERIAL       PRIMARY KEY,
                                 name                VARCHAR(150)    NOT NULL,
                                 sku                 VARCHAR(50)     NOT NULL,
                                 category            VARCHAR(50)     NOT NULL,
                                 stock_quantity      INTEGER         NOT NULL DEFAULT 0,
                                 low_stock_threshold INTEGER         NOT NULL DEFAULT 10,
                                 price_per_unit      NUMERIC(10,2)   NOT NULL,
                                 unit                VARCHAR(20)     NOT NULL,
                                 is_active           BOOLEAN         NOT NULL DEFAULT TRUE,
                                 version             BIGINT          NOT NULL DEFAULT 0,
                                 created_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
                                 updated_at          TIMESTAMPTZ     NOT NULL DEFAULT NOW(),

                                 CONSTRAINT uq_inventory_sku        UNIQUE (sku),
                                 CONSTRAINT chk_stock_non_negative  CHECK  (stock_quantity >= 0),
                                 CONSTRAINT chk_threshold_positive  CHECK  (low_stock_threshold > 0),
                                 CONSTRAINT chk_price_positive      CHECK  (price_per_unit > 0)
);

CREATE INDEX idx_inventory_sku      ON inventory_items(sku);
CREATE INDEX idx_inventory_category ON inventory_items(category);
CREATE INDEX idx_inventory_active   ON inventory_items(is_active);

-- ═══════════════════════════════════════════
-- INVENTORY TRANSACTIONS (ledger)
-- ═══════════════════════════════════════════
CREATE TABLE inventory_transactions (
                                        id               BIGSERIAL   PRIMARY KEY,
                                        item_id          BIGINT      NOT NULL,
                                        order_id         BIGINT,
                                        transaction_type VARCHAR(20) NOT NULL,
                                        quantity_change  INTEGER     NOT NULL,
                                        quantity_before  INTEGER     NOT NULL,
                                        quantity_after   INTEGER     NOT NULL,
                                        performed_by     BIGINT      NOT NULL,
                                        notes            TEXT,
                                        created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                                        CONSTRAINT fk_invtxn_item
                                            FOREIGN KEY (item_id) REFERENCES inventory_items(id),
                                        CONSTRAINT fk_invtxn_order
                                            FOREIGN KEY (order_id) REFERENCES orders(id),
                                        CONSTRAINT fk_invtxn_user
                                            FOREIGN KEY (performed_by) REFERENCES users(id),
                                        CONSTRAINT chk_invtxn_type CHECK (
                                            transaction_type IN ('STOCK_IN','CONSUMED','ADJUSTMENT','RETURNED')
                                            )
);

CREATE INDEX idx_invtxn_item     ON inventory_transactions(item_id);
CREATE INDEX idx_invtxn_order    ON inventory_transactions(order_id);
CREATE INDEX idx_invtxn_created  ON inventory_transactions(created_at DESC);