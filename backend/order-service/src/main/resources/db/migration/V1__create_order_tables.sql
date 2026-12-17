-- =============================================
-- EOIMS - Order Service
-- Migration: V1
-- Description: Create orders and order_items
-- =============================================

CREATE TABLE orders
(
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    order_number    VARCHAR(50) NOT NULL UNIQUE,

    customer_id     UUID NOT NULL,

    status          VARCHAR(30) NOT NULL DEFAULT 'CREATED',

    total_amount    NUMERIC(14, 2) NOT NULL,

    currency        VARCHAR(3) NOT NULL DEFAULT 'INR',

    failure_reason  VARCHAR(500),

    version         BIGINT NOT NULL DEFAULT 0,

    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_order_total_amount
        CHECK (total_amount >= 0),

    CONSTRAINT chk_order_status
        CHECK (
            status IN (
                'CREATED',
                'INVENTORY_RESERVED',
                'PAYMENT_PENDING',
                'CONFIRMED',
                'FAILED',
                'CANCELLED'
            )
        )
);

-- =============================================
-- Order Items
-- =============================================

CREATE TABLE order_items
(
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    order_id        UUID NOT NULL,

    product_id      UUID NOT NULL,

    sku             VARCHAR(100) NOT NULL,

    product_name    VARCHAR(255) NOT NULL,

    unit_price      NUMERIC(12, 2) NOT NULL,

    quantity        BIGINT NOT NULL,

    line_total      NUMERIC(14, 2) NOT NULL,

    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id)
        REFERENCES orders (id)
        ON DELETE CASCADE,

    CONSTRAINT chk_order_item_unit_price
        CHECK (unit_price >= 0),

    CONSTRAINT chk_order_item_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_order_item_line_total
        CHECK (line_total >= 0)
);

-- =============================================
-- Indexes
-- =============================================

CREATE INDEX idx_orders_customer_id
    ON orders (customer_id);

CREATE INDEX idx_orders_status
    ON orders (status);

CREATE INDEX idx_orders_created_at
    ON orders (created_at DESC);

CREATE INDEX idx_orders_customer_created
    ON orders (customer_id, created_at DESC);

CREATE INDEX idx_order_items_order_id
    ON order_items (order_id);

CREATE INDEX idx_order_items_product_id
    ON order_items (product_id);