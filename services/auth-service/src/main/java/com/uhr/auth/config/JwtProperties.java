package com.uhr.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "uhr.security.jwt")
public class JwtProperties {
    private String secret;
    private long accessTokenExpirationMs = 3_600_000L;
    private long refreshTokenExpirationMs = 604_800_000L;
}
