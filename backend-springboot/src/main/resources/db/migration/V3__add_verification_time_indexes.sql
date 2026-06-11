CREATE INDEX idx_verification_verified_at ON verification_logs(verified_at);
CREATE INDEX idx_verification_uid_verified_at ON verification_logs(certificate_uid, verified_at);
