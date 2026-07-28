package com.example.demo.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class PracticeAuthServiceTest {

    @Test
    void loginReturnsAccessTokenAndStoresRefreshTokenByUserAndDevice() {
        JwtPracticeUtil jwtPracticeUtil = new JwtPracticeUtil("test-secret", 3_600_000L, 2_592_000_000L);
        InMemoryRefreshTokenStore refreshTokenStore = new InMemoryRefreshTokenStore();
        PracticeAuthService authService = new PracticeAuthService(jwtPracticeUtil, refreshTokenStore);

        String accessToken = authService.login("test", "123456", "iphone");

        assertThat(accessToken).isNotBlank();
        assertThat(jwtPracticeUtil.getUsername(accessToken)).isEqualTo("test");
        assertThat(jwtPracticeUtil.getDeviceId(accessToken)).isEqualTo("iphone");

        String refreshToken = refreshTokenStore.find("test", "iphone");
        assertThat(jwtPracticeUtil.getUsername(refreshToken)).isEqualTo("test");
        assertThat(jwtPracticeUtil.getDeviceId(refreshToken)).isEqualTo("iphone");
        assertThat(jwtPracticeUtil.getTimestamp(refreshToken)).isEqualTo(jwtPracticeUtil.getTimestamp(accessToken));
    }

    private static class InMemoryRefreshTokenStore implements RefreshTokenStore {

        private final Map<String, String> tokens = new HashMap<>();

        @Override
        public void save(String username, String deviceId, String refreshToken) {
            tokens.put(username + ":" + deviceId, refreshToken);
        }

        @Override
        public String find(String username, String deviceId) {
            return tokens.get(username + ":" + deviceId);
        }
    }
}
