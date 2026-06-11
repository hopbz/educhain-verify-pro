package com.educhain.verify.service;

import com.educhain.verify.config.AppProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class IpfsService {
    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    public IpfsResult pinMetadata(Map<String, Object> metadata) {
        if (appProperties.getPinata().isEnabled() && appProperties.getPinata().getJwt() != null && !appProperties.getPinata().getJwt().isBlank()) {
            return pinToPinata(metadata);
        }
        return saveLocalMetadata(metadata);
    }

    private IpfsResult pinToPinata(Map<String, Object> metadata) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(appProperties.getPinata().getJwt());
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(metadata, headers);
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.postForObject(appProperties.getPinata().getEndpoint(), entity, Map.class);
            String cid = String.valueOf(response.get("IpfsHash"));
            return new IpfsResult(cid, "ipfs://" + cid);
        } catch (Exception e) {
            log.warn("Pinata upload failed; falling back to local metadata storage: {}", e.getMessage());
            return saveLocalMetadata(metadata);
        }
    }

    private IpfsResult saveLocalMetadata(Map<String, Object> metadata) {
        try {
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(metadata);
            String cid = "local-" + sha256(json).substring(0, 32);
            Path dir = Path.of(appProperties.getLocalIpfsDir());
            Files.createDirectories(dir);
            Files.writeString(dir.resolve(cid + ".json"), json, StandardCharsets.UTF_8);
            return new IpfsResult(cid, "local://" + dir.resolve(cid + ".json").toAbsolutePath());
        } catch (Exception e) {
            throw new IllegalStateException("Cannot save metadata", e);
        }
    }

    private String sha256(String input) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(digest.digest(input.getBytes(StandardCharsets.UTF_8)));
    }

    public record IpfsResult(String cid, String uri) {}
}
