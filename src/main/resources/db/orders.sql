CREATE TABLE IF NOT EXISTS orders (
    id           UUID PRIMARY KEY,
    number       INTEGER GENERATED ALWAYS AS IDENTITY UNIQUE,
    table_number INTEGER NOT NULL,
    waiter       VARCHAR(50) NOT NULL,
    created_at   TIMESTAMP NOT NULL,
    guests       INTEGER NOT NULL,
    status       VARCHAR(50) NOT NULL,
    paid_at      TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS order_items (
    id           UUID PRIMARY KEY,
    order_id     UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id   UUID NOT NULL,
    product_name VARCHAR(50) NOT NULL,
    category     VARCHAR(50) NOT NULL,
    price        NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    quantity     INTEGER NOT NULL CHECK (quantity > 0),
    note         VARCHAR(200) NOT NULL DEFAULT ''
    );

ALTER TABLE order_items
    ADD COLUMN IF NOT EXISTS product_id UUID;

UPDATE orders
SET status = 'ABGESCHLOSSEN'
WHERE status = 'SERVIERT' AND paid_at IS NOT NULL;