package com.educhain.verify.service;

import com.educhain.verify.entity.Certificate;
import com.educhain.verify.entity.Student;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;

@Service
public class CertificateHashService {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String hashIssuePayload(String uid, Student student, String title, String courseName, String grade,
                                   LocalDate issuedDate, LocalDate expiresDate) {
        return sha256Hex(canonical(uid, student.getStudentCode(), student.getFullName(), student.getEmail(),
                title, courseName, grade, issuedDate, expiresDate));
    }

    public String hashCertificate(Certificate certificate) {
        Student student = certificate.getStudent();
        return sha256Hex(canonical(certificate.getCertificateUid(), student.getStudentCode(),
                student.getFullName(), student.getEmail(), certificate.getTitle(), certificate.getCourseName(),
                certificate.getGrade(), certificate.getIssuedDate(), certificate.getExpiresDate()));
    }

    private String canonical(String uid, String studentCode, String name, String email, String title,
                             String course, String grade, LocalDate issued, LocalDate expires) {
        Map<String, String> payload = new TreeMap<>();
        payload.put("certificateUid", normalize(uid));
        payload.put("courseName", normalize(course));
        payload.put("expiresDate", expires == null ? "" : expires.toString());
        payload.put("grade", normalize(grade));
        payload.put("issuedDate", issued == null ? "" : issued.toString());
        payload.put("studentCode", normalize(studentCode));
        payload.put("studentEmail", normalize(email).toLowerCase());
        payload.put("studentName", normalize(name));
        payload.put("title", normalize(title));
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot canonicalize certificate payload", e);
        }
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return "0x" + HexFormat.of().formatHex(digest.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Cannot calculate SHA-256 hash", e);
        }
    }
}
