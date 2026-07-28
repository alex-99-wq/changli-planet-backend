package com.example.demo.auth;

import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class PracticeAuthService {

    private final JwtPracticeUtil jwtPracticeUtil;
    private final RefreshTokenStore refreshTokenStore;
    private final Map<String, String> users = Map.of(
            "test", "123456",
            "tom", "abc123"
    );

    public PracticeAuthService(JwtPracticeUtil jwtPracticeUtil, RefreshTokenStore refreshTokenStore) {
        this.jwtPracticeUtil = jwtPracticeUtil;
        this.refreshTokenStore = refreshTokenStore;
    }

    public String login(String username, String password, String deviceId) {
        String realPassword = users.get(username);
        if (realPassword == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (!realPassword.equals(password)) {
            throw new IllegalArgumentException("密码错误");
        }

        long timestamp = System.currentTimeMillis();
        String accessToken = jwtPracticeUtil.generateAccessToken(username, deviceId, timestamp);
        String refreshToken = jwtPracticeUtil.generateRefreshToken(username, deviceId, timestamp);

        refreshTokenStore.save(username, deviceId, refreshToken);

        return accessToken;
    }
}
