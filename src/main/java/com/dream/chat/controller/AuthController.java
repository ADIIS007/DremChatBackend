package com.dream.chat.controller;

import com.dream.chat.pojo.dto.*;
import com.dream.chat.service.AuthService;
import com.dream.chat.service.RateLimitService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@Slf4j
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private RateLimitService rateLimitService;

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Auth controller is working!");
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        log.info("REGISTER_ATTEMPT: email={}, phone={}", request.getEmail(), maskPhone(request.getPhoneNumber()));
        try {
            authService.register(request);
            log.info("REGISTER_SUCCESS: email={}", request.getEmail());
            return ResponseEntity.ok("User registered successfully. OTP sent to email.");
        } catch (Exception e) {
            log.error("REGISTER_FAILED: email={}, error={}", request.getEmail(), e.getMessage());
            throw e;
        }
    }

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@Valid @RequestBody OtpRequest request) {
        log.info("OTP_REQUEST: identifier={}, type={}", maskIdentifier(request.getUserIdentifier()), request.getIdentifierType());
        
        if (rateLimitService.isAuthRateLimited(request.getUserIdentifier())) {
            log.warn("OTP_RATE_LIMITED: identifier={}", maskIdentifier(request.getUserIdentifier()));
            return ResponseEntity.badRequest().body("Too many attempts. Try again later.");
        }
        
        try {
            authService.sendOtp(request);
            log.info("OTP_SENT: identifier={}", maskIdentifier(request.getUserIdentifier()));
            return ResponseEntity.ok("OTP sent successfully");
        } catch (Exception e) {
            log.error("OTP_SEND_FAILED: identifier={}, error={}", maskIdentifier(request.getUserIdentifier()), e.getMessage());
            throw e;
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        log.info("OTP_VERIFY_ATTEMPT: identifier={}", maskIdentifier(request.getUserIdentifier()));
        
        if (rateLimitService.isAuthRateLimited(request.getUserIdentifier())) {
            log.warn("OTP_VERIFY_RATE_LIMITED: identifier={}", maskIdentifier(request.getUserIdentifier()));
            return ResponseEntity.badRequest().body("Too many attempts. Try again later.");
        }
        
        try {
            AuthResponse response = authService.verifyOtp(request);
            MDC.put("userId", response.getUserId());
            log.info("LOGIN_SUCCESS: userId={}, email={}", response.getUserId(), response.getEmail());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("LOGIN_FAILED: identifier={}, error={}", maskIdentifier(request.getUserIdentifier()), e.getMessage());
            throw e;
        }
    }
    
    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return "****";
        return "****" + phone.substring(phone.length() - 4);
    }
    
    private String maskIdentifier(String identifier) {
        if (identifier == null) return "****";
        if (identifier.contains("@")) {
            String[] parts = identifier.split("@");
            return parts[0].substring(0, Math.min(2, parts[0].length())) + "****@" + parts[1];
        }
        return maskPhone(identifier);
    }
}
