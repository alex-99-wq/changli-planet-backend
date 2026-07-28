package com.example.demo.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

class PracticeAuthControllerTest {

    @Test
    void loginReturnsAccessTokenBody() {
        JwtPracticeUtil jwtPracticeUtil = new JwtPracticeUtil("test-secret", 3_600_000L, 2_592_000_000L);
        PracticeAuthService authService = new PracticeAuthService(jwtPracticeUtil, new InMemoryRefreshTokenStore());
        PracticeAuthController controller = new PracticeAuthController(authService);

        ResponseEntity<Map<String, String>> response = controller.login(
                new PracticeLoginRequest("test", "123456", "iphone")
        );

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).containsKey("accessToken");
        assertThat(jwtPracticeUtil.getUsername(response.getBody().get("accessToken"))).isEqualTo("test");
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
