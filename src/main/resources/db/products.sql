CREATE TABLE IF NOT EXISTS products (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    price       NUMERIC NOT NULL CHECK (price >= 0),
    description TEXT,
    available   BOOLEAN NOT NULL DEFAULT TRUE,
    category    VARCHAR(50) NOT NULL DEFAULT 'Speisen'
    );

ALTER TABLE products
    ADD COLUMN IF NOT EXISTS category VARCHAR(50) NOT NULL DEFAULT 'Speisen';