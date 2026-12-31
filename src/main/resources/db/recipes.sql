CREATE TABLE IF NOT EXISTS recipe_items (
    product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    ingredient_id UUID NOT NULL REFERENCES ingredients(id),
    amount NUMERIC NOT NULL CHECK (amount > 0),
    PRIMARY KEY (product_id, ingredient_id)
);
