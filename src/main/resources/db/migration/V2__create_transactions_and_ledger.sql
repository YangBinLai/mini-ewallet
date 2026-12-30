CREATE TABLE transactions (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    type       VARCHAR(20) NOT NULL,
    amount     DECIMAL(19,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_amount CHECK (amount > 0)
);

CREATE TABLE ledger_entries (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_id BIGINT NOT NULL,
    wallet_id      BIGINT NOT NULL,
    amount         DECIMAL(19,2) NOT NULL,   -- negative = debit, positive = credit
    balance_after  DECIMAL(19,2) NOT NULL,
    CONSTRAINT fk_ledger_tx FOREIGN KEY (transaction_id) REFERENCES transactions(id),
    CONSTRAINT fk_ledger_wallet FOREIGN KEY (wallet_id) REFERENCES wallets(id)
);