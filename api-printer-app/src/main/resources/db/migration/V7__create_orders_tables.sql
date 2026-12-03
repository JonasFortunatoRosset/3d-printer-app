CREATE TABLE orders (
    id           UUID           NOT NULL PRIMARY KEY,
    title        VARCHAR(150)   NOT NULL,
    description  VARCHAR(1000),
    status       VARCHAR(20)    NOT NULL,
    client_id    UUID           NOT NULL REFERENCES users (id),
    employee_id  UUID           REFERENCES users (id),
    total_amount NUMERIC(12, 2) NOT NULL,
    deadline     DATE,
    created_at   TIMESTAMP      NOT NULL,
    updated_at   TIMESTAMP
);

CREATE TABLE order_items (
    id                 UUID           NOT NULL PRIMARY KEY,
    order_id           UUID           NOT NULL REFERENCES orders (id),
    material_id        UUID           REFERENCES materials (id),
    printer_id         UUID           REFERENCES printers (id),
    description        VARCHAR(255)   NOT NULL,
    model_url          VARCHAR(500),
    weight_grams       NUMERIC(10, 2),
    print_time_minutes INTEGER,
    material_cost      NUMERIC(12, 2),
    energy_cost        NUMERIC(12, 2),
    printer_cost       NUMERIC(12, 2),
    subtotal           NUMERIC(12, 2)
);
