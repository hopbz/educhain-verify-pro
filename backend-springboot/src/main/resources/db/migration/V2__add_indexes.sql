CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_student_code ON students(student_code);
CREATE INDEX idx_student_email ON students(email);
CREATE INDEX idx_certificate_uid ON certificates(certificate_uid);
CREATE INDEX idx_certificate_hash ON certificates(certificate_hash);
CREATE INDEX idx_certificate_status ON certificates(status);
CREATE INDEX idx_verification_cert_uid ON verification_logs(certificate_uid);
CREATE INDEX idx_verification_result ON verification_logs(result);
