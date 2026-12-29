-- Tables for the payment, order, inventory, audit and outbox scenarios. All InnoDB (transactional).

CREATE TABLE payment (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference  VARCHAR(64)    NOT NULL,
    account_id BIGINT         NOT NULL,
    amount     DECIMAL(19, 2) NOT NULL,
    status     VARCHAR(20)    NOT NULL,
    CONSTRAINT uk_payment_reference UNIQUE (reference),
    CONSTRAINT fk_payment_account FOREIGN KEY (account_id) REFERENCES account (id)
) ENGINE = InnoDB;

CREATE TABLE audit_log (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    message    VARCHAR(255) NOT NULL,
    created_at DATETIME(6)  NOT NULL
) ENGINE = InnoDB;

CREATE TABLE purchase_order (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_sku VARCHAR(64) NOT NULL,
    quantity    INT         NOT NULL,
    status      VARCHAR(20) NOT NULL
) ENGINE = InnoDB;

CREATE TABLE inventory_item (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    sku     VARCHAR(64) NOT NULL,
    stock   INT         NOT NULL,
    version BIGINT      NOT NULL,
    CONSTRAINT uk_inventory_sku UNIQUE (sku)
) ENGINE = InnoDB;

CREATE TABLE outbox_message (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    type    VARCHAR(50)  NOT NULL,
    payload VARCHAR(500) NOT NULL,
    sent_at DATETIME(6)  NULL
) ENGINE = InnoDB;
