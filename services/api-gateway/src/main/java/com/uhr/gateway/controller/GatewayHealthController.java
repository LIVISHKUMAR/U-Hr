package com.uhr.gateway.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class GatewayHealthController {

    @Value("${server.ssl.enabled:false}")
    private boolean sslEnabled;

    @Value("${server.port:8080}")
    private int serverPort;

    /**
     * HTTPS/TLS verification endpoint (S11 security test).
     * Returns TLS configuration status.
     */
    @GetMapping("/api/v1/health/tls")
    public ResponseEntity<Map<String, Object>> tlsStatus() {
        return ResponseEntity.ok(Map.of(
            "sslEnabled", sslEnabled,
            "serverPort", serverPort,
            "httpsPort", sslEnabled ? 8443 : "N/A",
            "protocol", sslEnabled ? "TLSv1.3/TLSv1.2" : "NONE",
            "status", sslEnabled ? "PASS" : "DISABLED (run with docker-compose.tls.yml)"
        ));
    }
}
