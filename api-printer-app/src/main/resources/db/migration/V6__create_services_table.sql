CREATE TABLE services (
    id             UUID           NOT NULL PRIMARY KEY,
    name           VARCHAR(100)   NOT NULL UNIQUE,
    description    VARCHAR(500),
    price_per_hour NUMERIC(10, 2) NOT NULL,
    active         BOOLEAN        NOT NULL
);
