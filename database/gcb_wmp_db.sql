CREATE DATABASE IF NOT EXISTS gcb_wmp_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE gcb_wmp_db;
-- The backend also maintains these tables through Hibernate ddl-auto=update.
CREATE TABLE IF NOT EXISTS roles (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(40) NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(190) NOT NULL UNIQUE,
  mobile_number VARCHAR(24) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  address VARCHAR(255) NOT NULL,
  date_of_birth DATE NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  token_version BIGINT NOT NULL DEFAULT 0,
  INDEX ix_users_email (email)
);
CREATE TABLE IF NOT EXISTS user_roles (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles(id)
);
CREATE TABLE IF NOT EXISTS accounts (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  account_number VARCHAR(24) NOT NULL UNIQUE,
  customer_id BIGINT NOT NULL,
  type VARCHAR(20) NOT NULL,
  balance DECIMAL(19,2) NOT NULL DEFAULT 0.00,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  version BIGINT NOT NULL DEFAULT 0,
  INDEX ix_accounts_owner (customer_id),
  CONSTRAINT fk_accounts_customer FOREIGN KEY (customer_id) REFERENCES users(id),
  CONSTRAINT chk_accounts_balance CHECK (balance >= 0)
);
CREATE TABLE IF NOT EXISTS transactions (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  reference_number VARCHAR(40) NOT NULL UNIQUE,
  source_account_id BIGINT NOT NULL,
  destination_account_id BIGINT NOT NULL,
  amount DECIMAL(19,2) NOT NULL,
  type VARCHAR(20) NOT NULL DEFAULT 'TRANSFER',
  status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
  description VARCHAR(255),
  idempotency_key VARCHAR(80) NOT NULL UNIQUE,
  request_fingerprint VARCHAR(64) NOT NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  INDEX ix_tx_source_date (source_account_id, created_at),
  INDEX ix_tx_destination_date (destination_account_id, created_at),
  CONSTRAINT fk_tx_source FOREIGN KEY (source_account_id) REFERENCES accounts(id),
  CONSTRAINT fk_tx_destination FOREIGN KEY (destination_account_id) REFERENCES accounts(id),
  CONSTRAINT chk_tx_amount CHECK (amount > 0),
  CONSTRAINT chk_tx_accounts CHECK (source_account_id <> destination_account_id)
);
