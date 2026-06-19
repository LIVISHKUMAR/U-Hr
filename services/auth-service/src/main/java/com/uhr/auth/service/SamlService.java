package com.uhr.auth.service;

import com.uhr.auth.entity.SsoProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

/**
 * SAML 2.0 Service Provider stub for SSO integration.
 * Generates AuthnRequest redirect URLs for IdP-initiated login.
 * In production, use Spring Security SAML or Onelogin toolkit.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SamlService {

    private final SsoMfaService ssoMfaService;

    /**
     * Build a SAML AuthnRequest redirect URL for the given SSO provider.
     * Returns the IdP SSO URL with SAMLRequest query parameter.
     */
    public String buildAuthnRequest(UUID providerId, String relayState) {
        SsoProvider provider = ssoMfaService.getSsoProvider(providerId);
        if (provider == null || !"SAML".equalsIgnoreCase(provider.getProtocol())) {
            throw new RuntimeException("Invalid SAML provider: " + providerId);
        }

        String issuer = provider.getIssuer() != null ? provider.getIssuer() : "urn:uhr:sp";
        String acsUrl = provider.getRedirectUri() != null ? provider.getRedirectUri() : "http://localhost:8080/api/v1/auth/sso/saml/acs";
        String requestId = "_" + UUID.randomUUID().toString();
        String issueInstant = Instant.now().toString();

        // Build AuthnRequest XML
        String authnRequest = String.format(
            "<samlp:AuthnRequest xmlns:samlp=\"urn:oasis:names:tc:SAML:2.0:protocol\" "
            + "xmlns:saml=\"urn:oasis:names:tc:SAML:2.0:assertion\" "
            + "ID=\"%s\" Version=\"2.0\" IssueInstant=\"%s\" "
            + "AssertionConsumerServiceURL=\"%s\" ProtocolBinding=\"urn:oasis:names:tc:SAML:2.0:bindings:HTTP-POST\">"
            + "<saml:Issuer>%s</saml:Issuer>"
            + "<samlp:NameIDPolicy Format=\"urn:oasis:names:tc:SAML:1.1:nameid-format:emailAddress\" AllowCreate=\"true\"/>"
            + "</samlp:AuthnRequest>",
            requestId, issueInstant, acsUrl, issuer
        );

        String encoded = Base64.getEncoder().encodeToString(authnRequest.getBytes(StandardCharsets.UTF_8));
        String ssoUrl = provider.getAuthorizationUrl();

        StringBuilder redirectUrl = new StringBuilder(ssoUrl);
        redirectUrl.append("?SAMLRequest=").append(URLEncoder.encode(encoded, StandardCharsets.UTF_8));
        if (relayState != null && !relayState.isBlank()) {
            redirectUrl.append("&RelayState=").append(URLEncoder.encode(relayState, StandardCharsets.UTF_8));
        }

        log.info("Generated SAML AuthnRequest for provider {} -> {}", provider.getName(), ssoUrl);
        return redirectUrl.toString();
    }

    /**
     * Validate a SAML Response (stub).
     * In production, validate signature, decrypt assertion, extract NameID.
     */
    public String validateSamlResponse(String samlResponse, String expectedIssuer) {
        // Stub: In production, use OpenSAML or Spring Security SAML to:
        // 1. Decode Base64 response
        // 2. Validate XML signature
        // 3. Check issuer matches expected
        // 4. Check NotOnOrAfter expiry
        // 5. Extract NameID (email) and attributes
        log.warn("SAML response validation is a stub — returning mock user");
        return "stub-user@uhr.com";
    }
}
