package com.dream.chat.config;

import com.dream.chat.service.EmailService;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Primary
@Profile("test")
public class TestEmailService extends EmailService {
    
    @Override
    public void sendOtp(String email, String otp) {
        // Do nothing - mock email sending for tests
    }
}