package com.example.demo.auth;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.auth0.jwt.exceptions.JWTVerificationException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class PracticeTokenInterceptor implements HandlerInterceptor {

    private final JwtPracticeUtil jwtPracticeUtil;
    private final RefreshTokenStore refreshTokenStore;

    public PracticeTokenInterceptor(JwtPracticeUtil jwtPracticeUtil, RefreshTokenStore refreshTokenStore) {
        this.jwtPracticeUtil = jwtPracticeUtil;
        this.refreshTokenStore = refreshTokenStore;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        try {
            String accessToken = authorization.substring(7);
            String username = jwtPracticeUtil.getUsername(accessToken);
            String deviceId = jwtPracticeUtil.getDeviceId(accessToken);
            Long accessTimestamp = jwtPracticeUtil.getTimestamp(accessToken);

            String refreshToken = refreshTokenStore.find(username, deviceId);
            if (refreshToken == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }

            Long refreshTimestamp = jwtPracticeUtil.getTimestamp(refreshToken);
            if (!accessTimestamp.equals(refreshTimestamp)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
        } catch (JWTVerificationException e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }

        return true;
    }
}
