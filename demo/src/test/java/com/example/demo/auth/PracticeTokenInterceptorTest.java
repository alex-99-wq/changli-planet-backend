package com.example.demo.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class PracticeTokenInterceptorTest {

    @Test
    void preHandleAllowsCurrentLoginToken() throws Exception {
        JwtPracticeUtil jwtPracticeUtil = new JwtPracticeUtil("test-secret", 3_600_000L, 2_592_000_000L);
        InMemoryRefreshTokenStore refreshTokenStore = new InMemoryRefreshTokenStore();
        PracticeTokenInterceptor interceptor = new PracticeTokenInterceptor(jwtPracticeUtil, refreshTokenStore);

        long timestamp = System.currentTimeMillis();
        String accessToken = jwtPracticeUtil.generateAccessToken("test", "iphone", timestamp);
        String refreshToken = jwtPracticeUtil.generateRefreshToken("test", "iphone", timestamp);
        refreshTokenStore.save("test", "iphone", refreshToken);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + accessToken);
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertThat(allowed).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void preHandleRejectsMalformedAccessToken() throws Exception {
        JwtPracticeUtil jwtPracticeUtil = new JwtPracticeUtil("test-secret", 3_600_000L, 2_592_000_000L);
        PracticeTokenInterceptor interceptor = new PracticeTokenInterceptor(jwtPracticeUtil, new InMemoryRefreshTokenStore());

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer not-a-jwt");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean allowed = interceptor.preHandle(request, response, new Object());

        assertThat(allowed).isFalse();
        assertThat(response.getStatus()).isEqualTo(401);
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
