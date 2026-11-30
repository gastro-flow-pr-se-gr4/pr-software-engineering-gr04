CREATE TABLE IF NOT EXISTS products (
    id          UUID PRIMARY KEY,
    name        TEXT NOT NULL,
    price       NUMERIC NOT NULL CHECK (price >= 0),
    description VARCHAR(200),
    available   BOOLEAN NOT NULL DEFAULT TRUE
    );