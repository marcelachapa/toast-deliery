CREATE TABLE orders (
    id         BIGSERIAL PRIMARY KEY,
    status     VARCHAR(32)  NOT NULL,
    version    BIGINT       NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT orders_status_check CHECK (
        status IN ('PLACED', 'ACCEPTED', 'DRIVER_ASSIGNED', 'PICKED_UP', 'DELIVERED', 'CANCELLED')
    )
);
