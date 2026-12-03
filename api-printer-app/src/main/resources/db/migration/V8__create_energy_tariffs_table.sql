CREATE TABLE energy_tariffs (
    id            UUID           NOT NULL PRIMARY KEY,
    price_per_kwh NUMERIC(10, 4) NOT NULL,
    valid_from    DATE           NOT NULL UNIQUE
);

ALTER TABLE orders ADD COLUMN energy_tariff_id UUID REFERENCES energy_tariffs (id);
