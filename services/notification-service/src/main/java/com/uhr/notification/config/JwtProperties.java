package com.uhr.notification.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {
    private String secret = "dXJjcmVhdGVkLXNlY3JldC1rZXktZm9yLXVoci1wbGF0Zm9ybS0yMDI0LXNlY3VyZS1rZXk=";
}
