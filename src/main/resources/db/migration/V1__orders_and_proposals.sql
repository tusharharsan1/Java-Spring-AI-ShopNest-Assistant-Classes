-- Class 3: the state of the workflow lives in the database, not in the model's memory.
CREATE TABLE orders (
    id           BINARY(16)     NOT NULL PRIMARY KEY,
    user_id      VARCHAR(64)    NOT NULL,
    product_id   VARCHAR(36)    NOT NULL,
    product_name VARCHAR(255)   NOT NULL,
    unit_price   DECIMAL(19, 2) NOT NULL,
    quantity     INT            NOT NULL,
    status       VARCHAR(20)    NOT NULL
);

CREATE TABLE proposal (
    id         BINARY(16)     NOT NULL PRIMARY KEY,
    user_id    VARCHAR(64)    NOT NULL,
    action     VARCHAR(20)    NOT NULL,
    product_id VARCHAR(36),
    quantity   INT,
    unit_price DECIMAL(19, 2),
    order_id   BINARY(16),
    summary    VARCHAR(500)   NOT NULL,
    expires_at TIMESTAMP(6)   NOT NULL,
    confirmed  BOOLEAN        NOT NULL,
    version    BIGINT         NOT NULL
);
