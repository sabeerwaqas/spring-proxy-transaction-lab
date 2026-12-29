-- Bank accounts: the first realistic table. Later experiments add payments, orders and inventory.
CREATE TABLE account (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner   VARCHAR(100)   NOT NULL,
    balance DECIMAL(19, 2) NOT NULL
) ENGINE = InnoDB; -- InnoDB is the engine that supports transactions; MyISAM would ignore rollbacks.
