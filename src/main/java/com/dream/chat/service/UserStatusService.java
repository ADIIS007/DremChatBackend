package com.dream.chat.service;

import com.dream.chat.pojo.enums.UserNetworkStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class UserStatusService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    public void setUserOnline(String userId, String sessionId) {
        redisTemplate.opsForValue().set("user:status:" + userId, UserNetworkStatus.ONLINE.toString(), 30, TimeUnit.MINUTES);
        redisTemplate.opsForValue().set("user:session:" + userId, sessionId, 30, TimeUnit.MINUTES);
    }

    public void setUserOffline(String userId) {
        redisTemplate.delete("user:status:" + userId);
        redisTemplate.delete("user:session:" + userId);
    }
    
    public String getUserSessionId(String userId) {
        return redisTemplate.opsForValue().get("user:session:" + userId);
    }

    public boolean isUserOnline(String userId) {
        String status = redisTemplate.opsForValue().get("user:status:" + userId);
        return UserNetworkStatus.ONLINE.toString().equals(status);
    }
}