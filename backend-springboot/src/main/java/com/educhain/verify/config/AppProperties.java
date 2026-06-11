package com.educhain.verify.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProperties {
    private String publicVerifyBaseUrl;
    private List<String> corsAllowedOrigins = new ArrayList<>();
    private Jwt jwt = new Jwt();
    private Blockchain blockchain = new Blockchain();
    private Pinata pinata = new Pinata();
    private String localIpfsDir;
    private String setupToken;

    @Getter
    @Setter
    public static class Jwt {
        private String secret;
        private long expirationMinutes;
    }

    @Getter
    @Setter
    public static class Blockchain {
        private boolean enabled;
        private String rpcUrl;
        private String contractAddress;
        private String issuerPrivateKey;
        private String issuerPrivateKeyFile;
    }

    @Getter
    @Setter
    public static class Pinata {
        private boolean enabled;
        private String jwt;
        private String endpoint;
    }
}
