package com.dream.chat.service;

import com.dream.chat.pojo.data.User;
import com.dream.chat.pojo.dto.*;
import com.dream.chat.pojo.enums.IdentifierType;
import com.dream.chat.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private EmailService emailService;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void testRegisterSuccess() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");
        request.setPhoneNumber("1234567890");

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.existsByPhoneNumber("1234567890")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(createTestUser());

        OtpRequest result = authService.register(request);

        assertThat(result.getUserIdentifier()).isEqualTo("test@example.com");
        assertThat(result.getIdentifierType()).isEqualTo(IdentifierType.EMAIL);
        verify(userRepository).save(any(User.class));
        verify(emailService).sendOtp(eq("test@example.com"), anyString());
    }

    @Test
    void testVerifyOtpSuccess() {
        OtpVerifyRequest request = new OtpVerifyRequest();
        request.setUserIdentifier("test@example.com");
        request.setOtp("123456");

        User user = createTestUser();
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(valueOperations.get("otp:test@example.com")).thenReturn("123456");
        when(jwtService.generateToken(any(User.class))).thenReturn("test-token");
        when(userRepository.save(any(User.class))).thenReturn(user);

        AuthResponse response = authService.verifyOtp(request);

        assertThat(response.getToken()).isEqualTo("test-token");
        assertThat(response.getEmail()).isEqualTo("test@example.com");
        verify(redisTemplate).delete("otp:test@example.com");
    }

    private User createTestUser() {
        return User.builder()
                .id("testId")
                .email("test@example.com")
                .phoneNumber("1234567890")
                .verified(false)
                .premium(false)
                .createdAt(LocalDateTime.now())
                .build();
    }
}