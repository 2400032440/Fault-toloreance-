CREATE DATABASE IF NOT EXISTS digital_wallet;
USE digital_wallet;

-- Spring Data JPA creates/updates the tables from the entity definitions.
-- This file documents the intended core schema.
CREATE TABLE IF NOT EXISTS wallets (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  owner_email VARCHAR(255) NOT NULL UNIQUE,
  balance DECIMAL(19,2) NOT NULL DEFAULT 0.00,
  version BIGINT
);

CREATE TABLE IF NOT EXISTS ledger_entries (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  wallet_id BIGINT NOT NULL,
  entry_type VARCHAR(20) NOT NULL,
  amount DECIMAL(19,2) NOT NULL,
  balance_after DECIMAL(19,2) NOT NULL,
  reference_id VARCHAR(255) NOT NULL,
  created_at TIMESTAMP(6) NOT NULL,
  INDEX idx_ledger_wallet_created (wallet_id, created_at),
  INDEX idx_ledger_reference (reference_id)
);
