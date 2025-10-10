package com.dream.chat.integration;

import com.dream.chat.pojo.data.User;
import com.dream.chat.pojo.dto.*;
import com.dream.chat.pojo.enums.IdentifierType;
import com.dream.chat.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
public class EndToEndTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void testDatabaseConnectivity() {
        User user = User.builder()
                .email("e2e@test.com")
                .phoneNumber("9999999999")
                .verified(false)
                .premium(false)
                .createdAt(java.time.LocalDateTime.now())
                .build();

        User saved = userRepository.save(user);
        assertThat(saved.getId()).isNotNull();
        assertThat(userRepository.existsByEmail("e2e@test.com")).isTrue();
    }
}