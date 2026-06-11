CREATE DATABASE IF NOT EXISTS educhain_verify CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE educhain_verify;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(30) NOT NULL,
  wallet_address VARCHAR(100),
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS students (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  student_code VARCHAR(40) NOT NULL UNIQUE,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL,
  major VARCHAR(120),
  wallet_address VARCHAR(100),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS certificates (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  certificate_uid VARCHAR(80) NOT NULL UNIQUE,
  student_id BIGINT NOT NULL,
  issuer_id BIGINT NOT NULL,
  title VARCHAR(180) NOT NULL,
  course_name VARCHAR(180) NOT NULL,
  description TEXT,
  grade VARCHAR(30),
  issued_date DATE NOT NULL,
  expires_date DATE,
  certificate_hash VARCHAR(90) NOT NULL,
  ipfs_cid VARCHAR(160),
  metadata_uri VARCHAR(300),
  qr_verify_url VARCHAR(300),
  blockchain_tx_hash VARCHAR(90),
  token_id BIGINT,
  status VARCHAR(30) NOT NULL,
  revoke_reason TEXT,
  revoked_at TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL,
  CONSTRAINT fk_cert_student FOREIGN KEY (student_id) REFERENCES students(id),
  CONSTRAINT fk_cert_issuer FOREIGN KEY (issuer_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS verification_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  certificate_uid VARCHAR(80) NOT NULL,
  result VARCHAR(30) NOT NULL,
  verifier_ip VARCHAR(80),
  user_agent VARCHAR(255),
  verified_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_verification_verified_at ON verification_logs(verified_at);
CREATE INDEX idx_verification_uid_verified_at ON verification_logs(certificate_uid, verified_at);
