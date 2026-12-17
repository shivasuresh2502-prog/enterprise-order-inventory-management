-- ==========================================
-- 1. Inventory Table
-- ==========================================

CREATE TABLE inventory (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    product_id UUID NOT NULL UNIQUE,

    available_quantity BIGINT NOT NULL DEFAULT 0,

    reserved_quantity BIGINT NOT NULL DEFAULT 0,

    version BIGINT NOT NULL DEFAULT 0,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_inventory_available_quantity
        CHECK (available_quantity >= 0),

    CONSTRAINT chk_inventory_reserved_quantity
        CHECK (reserved_quantity >= 0)
);

CREATE INDEX idx_inventory_product_id
    ON inventory(product_id);


-- ==========================================
-- 2. Inventory Reservations Table
-- ==========================================

CREATE TABLE inventory_reservations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    order_id UUID NOT NULL UNIQUE,

    status VARCHAR(20) NOT NULL,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_inventory_reservation_status
        CHECK (status IN ('RESERVED', 'CONFIRMED', 'RELEASED', 'EXPIRED'))
);

CREATE INDEX idx_inventory_reservations_order_id
    ON inventory_reservations(order_id);

CREATE INDEX idx_inventory_reservations_status
    ON inventory_reservations(status);


-- ==========================================
-- 3. Inventory Reservation Items Table
-- ==========================================

CREATE TABLE inventory_reservation_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    reservation_id UUID NOT NULL,

    product_id UUID NOT NULL,

    quantity BIGINT NOT NULL,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_reservation_items_reservation
        FOREIGN KEY (reservation_id)
        REFERENCES inventory_reservations(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_reservation_item_quantity
        CHECK (quantity > 0),

    CONSTRAINT uk_reservation_product
        UNIQUE (reservation_id, product_id)
);

CREATE INDEX idx_reservation_items_product_id
    ON inventory_reservation_items(product_id);