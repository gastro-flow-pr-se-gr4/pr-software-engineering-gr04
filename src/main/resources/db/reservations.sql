CREATE TABLE IF NOT EXISTS reservations (
    id UUID PRIMARY KEY,
    table_number INTEGER NOT NULL CHECK (table_number > 0),
    guest_name VARCHAR(100) NOT NULL,
    phone VARCHAR(50),
    email VARCHAR(100),
    guests INTEGER NOT NULL CHECK (guests > 0),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'BESTAETIGT',
    notes TEXT,
    CHECK (end_time > start_time)
)