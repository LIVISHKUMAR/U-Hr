package com.uhr.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.uhr.auth.dto.LoginRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test for the auth-service. Requires a running PostgreSQL on
 * localhost:5432 with the schema applied. Uses the default admin user
 * (admin@uhr / admin123) seeded on startup.
 *
 * Run with: mvn -pl services/auth-service test
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthServiceIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void login_withValidCredentials_returnsJwt() throws Exception {
        LoginRequest req = new LoginRequest("admin@uhr", "admin123");
        MvcResult result = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.user.username").value("admin@uhr"))
                .andExpect(jsonPath("$.user.role").value("SUPER_ADMIN"))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        Map<?, ?> json = objectMapper.readValue(body, Map.class);
        assertNotNull(json.get("accessToken"));
        assertTrue(((String) json.get("accessToken")).startsWith("eyJ")); // JWT
    }

    @Test
    void login_withWrongPassword_returns401() throws Exception {
        LoginRequest req = new LoginRequest("admin@uhr", "wrong-password");
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void login_withBlankUsername_returns400() throws Exception {
        LoginRequest req = new LoginRequest("", "admin123");
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }
}
