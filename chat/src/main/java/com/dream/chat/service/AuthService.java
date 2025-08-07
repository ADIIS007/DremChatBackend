package com.dream.chat.service;

import com.dream.chat.pojo.data.User;
import com.dream.chat.pojo.dto.*;
import com.dream.chat.pojo.enums.IdentifierType;
import com.dream.chat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    public OtpRequest register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new RuntimeException("Phone Number already exists");
        }

        User user = User.builder()
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .verified(false)
                .premium(false)
                .createdAt(LocalDateTime.now())
                .build();

        userRepository.save(user);

        // Send OTP after user creation
        String otp = String.format("%06d", new Random().nextInt(999999));
        redisTemplate.opsForValue().set("otp:" + user.getEmail(), otp, 5, TimeUnit.MINUTES);
        emailService.sendOtp(user.getEmail(), otp);

        return new OtpRequest(user.getEmail(), IdentifierType.EMAIL);
    }

    public OtpRequest sendOtp(OtpRequest request) {

        if(request.getIdentifierType().equals(IdentifierType.EMAIL)) {
            User user = userRepository.findByEmail(request.getUserIdentifier())
                    .orElseThrow(() -> new RuntimeException("Invalid credentials"));

            String otp = String.format("%06d", new Random().nextInt(999999));
            redisTemplate.opsForValue().set("otp:" + user.getEmail(), otp, 5, TimeUnit.MINUTES);
            emailService.sendOtp(user.getEmail(), otp);

            return request;
        } else {
            User user = userRepository.findByPhoneNumber(request.getUserIdentifier())
                    .orElseThrow(() -> new RuntimeException("Invalid credentials"));

            throw new RuntimeException("Phone number login not supported. Please use email.");
        }
    }


    public AuthResponse verifyOtp(OtpVerifyRequest request) {

        User user = userRepository.findByEmail(request.getUserIdentifier())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String storedOtp = redisTemplate.opsForValue().get("otp:" + user.getEmail());

        if (storedOtp == null || !storedOtp.equals(request.getOtp())) {
            throw new RuntimeException("Invalid or expired OTP");
        }

        user.setVerified(true);
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);

        redisTemplate.delete("otp:" + user.getEmail());

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, user.getEmail(), user.getPhoneNumber(), user.getId(), user.isVerified());
    }
}
