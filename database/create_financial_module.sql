CREATE DATABASE IF NOT EXISTS erp_financial CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE erp_financial;

CREATE TABLE IF NOT EXISTS accounts (
    id CHAR(36) PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    type VARCHAR(30) NOT NULL,
    description VARCHAR(255),
    parent_id CHAR(36),
    CONSTRAINT fk_accounts_parent FOREIGN KEY (parent_id) REFERENCES accounts(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS financial_transactions (
    id CHAR(36) PRIMARY KEY,
    transaction_date DATE NOT NULL,
    description VARCHAR(160) NOT NULL,
    reference VARCHAR(80),
    total_debit DECIMAL(15,2) NOT NULL,
    total_credit DECIMAL(15,2) NOT NULL,
    INDEX idx_financial_transactions_date (transaction_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transaction_entries (
    id CHAR(36) PRIMARY KEY,
    transaction_id CHAR(36) NOT NULL,
    account_id CHAR(36) NOT NULL,
    debit DECIMAL(15,2) NOT NULL,
    credit DECIMAL(15,2) NOT NULL,
    CONSTRAINT fk_entries_transaction FOREIGN KEY (transaction_id) REFERENCES financial_transactions(id) ON DELETE CASCADE,
    CONSTRAINT fk_entries_account FOREIGN KEY (account_id) REFERENCES accounts(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS invoices (
    id CHAR(36) PRIMARY KEY,
    invoice_number VARCHAR(60) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    customer_name VARCHAR(120),
    vendor_name VARCHAR(120),
    amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    description VARCHAR(255),
    INDEX idx_invoices_number (invoice_number),
    INDEX idx_invoices_due_date (due_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payments (
    id CHAR(36) PRIMARY KEY,
    invoice_id CHAR(36) NOT NULL,
    payment_date DATE NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    method VARCHAR(40),
    reference VARCHAR(80),
    notes VARCHAR(255),
    CONSTRAINT fk_payments_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE CASCADE,
    INDEX idx_payments_date (payment_date)
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW vw_account_balances AS
SELECT a.id,
       a.code,
       a.name,
       a.type,
       COALESCE(SUM(e.debit - e.credit), 0) AS balance
FROM accounts a
LEFT JOIN transaction_entries e ON e.account_id = a.id
GROUP BY a.id, a.code, a.name, a.type;

