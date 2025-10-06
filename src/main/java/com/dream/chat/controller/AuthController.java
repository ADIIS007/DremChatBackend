package com.dream.chat.controller;

import com.dream.chat.pojo.dto.*;
import com.dream.chat.service.AuthService;
import com.dream.chat.service.RateLimitService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private RateLimitService rateLimitService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.ok("User registered successfully. OTP sent to email.");
    }

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(@Valid @RequestBody OtpRequest request) {
        if (rateLimitService.isAuthRateLimited(request.getUserIdentifier())) {
            return ResponseEntity.badRequest().body("Too many attempts. Try again later.");
        }
        authService.sendOtp(request);
        return ResponseEntity.ok("OTP sent successfully");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        if (rateLimitService.isAuthRateLimited(request.getUserIdentifier())) {
            return ResponseEntity.badRequest().body("Too many attempts. Try again later.");
        }
        return ResponseEntity.ok(authService.verifyOtp(request));
    }
}
