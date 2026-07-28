package com.example.demo.auth;

import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisRefreshTokenStore implements RefreshTokenStore {

    private final StringRedisTemplate stringRedisTemplate;

    public RedisRefreshTokenStore(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public void save(String username, String deviceId, String refreshToken) {
        stringRedisTemplate.opsForValue().set(buildKey(username, deviceId), refreshToken, 30L, TimeUnit.DAYS);
    }

    @Override
    public String find(String username, String deviceId) {
        return stringRedisTemplate.opsForValue().get(buildKey(username, deviceId));
    }

    private String buildKey(String username, String deviceId) {
        return "refresh:" + username + ":" + deviceId;
    }
}
