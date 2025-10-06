package com.dream.chat.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimitConfig {
    
    // Rate limiting constants
    public static final int MAX_MESSAGES_PER_MINUTE = 10;
    public static final int MAX_AUTH_ATTEMPTS_PER_HOUR = 5;
    public static final int MAX_WEBSOCKET_CONNECTIONS_PER_IP = 5;
    
    // For premium users (future enhancement)
    public static final int PREMIUM_MAX_MESSAGES_PER_MINUTE = 50;
}