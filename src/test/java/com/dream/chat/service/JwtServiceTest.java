package com.dream.chat.service;

import com.dream.chat.pojo.data.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id("testId123")
                .email("test@example.com")
                .phoneNumber("1234567890")
                .verified(true)
                .premium(false)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGenerateToken() {
        String token = jwtService.generateToken(testUser);
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
    }

    @Test
    void testExtractEmail() {
        String token = jwtService.generateToken(testUser);
        String extractedEmail = jwtService.extractEmail(token);
        assertThat(extractedEmail).isEqualTo("test@example.com");
    }

    @Test
    void testExtractId() {
        String token = jwtService.generateToken(testUser);
        String extractedId = jwtService.extractId(token);
        assertThat(extractedId).isEqualTo("testId123");
    }

    @Test
    void testTokenValidation() {
        String token = jwtService.generateToken(testUser);
        assertThat(jwtService.isTokenValid(token)).isTrue();
        assertThat(jwtService.isTokenValid("invalid-token")).isFalse();
    }
}