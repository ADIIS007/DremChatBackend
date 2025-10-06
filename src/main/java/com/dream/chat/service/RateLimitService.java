package com.dream.chat.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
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
            return false;
        }
        
        int currentCount = Integer.parseInt(count);
        if (currentCount >= MAX_MESSAGES_PER_MINUTE) {
            return true;
        }
        
        redisTemplate.opsForValue().increment(key);
        return false;
    }

    public boolean isAuthRateLimited(String identifier) {
        String key = "rate:auth:" + identifier;
        String count = redisTemplate.opsForValue().get(key);
        
        if (count == null) {
            redisTemplate.opsForValue().set(key, "1", 1, TimeUnit.HOURS);
            return false;
        }
        
        int currentCount = Integer.parseInt(count);
        if (currentCount >= MAX_AUTH_ATTEMPTS_PER_HOUR) {
            return true;
        }
        
        redisTemplate.opsForValue().increment(key);
        return false;
    }
}