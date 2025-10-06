package com.dream.chat.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class RateLimitService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final int MAX_MESSAGES_PER_MINUTE = 10;
    private static final int MAX_AUTH_ATTEMPTS_PER_HOUR = 5;

    public boolean isMessageRateLimited(String userId) {
        String key = "rate:message:" + userId;
        String count = redisTemplate.opsForValue().get(key);
        
        if (count == null) {
            redisTemplate.opsForValue().set(key, "1", 1, TimeUnit.MINUTES);
            log.debug("RATE_LIMIT_INIT: userId={} type=message count=1", userId);
            return false;
        }
        
        int currentCount = Integer.parseInt(count);
        if (currentCount >= MAX_MESSAGES_PER_MINUTE) {
            log.warn("RATE_LIMIT_EXCEEDED: userId={} type=message count={} limit={}", userId, currentCount, MAX_MESSAGES_PER_MINUTE);
            return true;
        }
        
        redisTemplate.opsForValue().increment(key);
        log.debug("RATE_LIMIT_INCREMENT: userId={} type=message count={}", userId, currentCount + 1);
        return false;
    }

    public boolean isAuthRateLimited(String identifier) {
        String key = "rate:auth:" + identifier;
        String count = redisTemplate.opsForValue().get(key);
        
        if (count == null) {
            redisTemplate.opsForValue().set(key, "1", 1, TimeUnit.HOURS);
            log.debug("RATE_LIMIT_INIT: identifier={} type=auth count=1", maskIdentifier(identifier));
            return false;
        }
        
        int currentCount = Integer.parseInt(count);
        if (currentCount >= MAX_AUTH_ATTEMPTS_PER_HOUR) {
            log.warn("RATE_LIMIT_EXCEEDED: identifier={} type=auth count={} limit={}", maskIdentifier(identifier), currentCount, MAX_AUTH_ATTEMPTS_PER_HOUR);
            return true;
        }
        
        redisTemplate.opsForValue().increment(key);
        log.debug("RATE_LIMIT_INCREMENT: identifier={} type=auth count={}", maskIdentifier(identifier), currentCount + 1);
        return false;
    }
    
    private String maskIdentifier(String identifier) {
        if (identifier == null) return "****";
        if (identifier.contains("@")) {
            String[] parts = identifier.split("@");
            return parts[0].substring(0, Math.min(2, parts[0].length())) + "****@" + parts[1];
        }
        return "****" + identifier.substring(Math.max(0, identifier.length() - 4));
    }
}