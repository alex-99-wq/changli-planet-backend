package com.example.demo.auth;

import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;

@Component
public class JwtPracticeUtil {

    private final String secret;
    private final long accessTokenExpirationMillis;
    private final long refreshTokenExpirationMillis;

    public JwtPracticeUtil(
            @Value("${practice.jwt.secret:practice-secret}") String secret,
            @Value("${practice.jwt.access-expiration:3600000}") long accessTokenExpirationMillis,
            @Value("${practice.jwt.refresh-expiration:2592000000}") long refreshTokenExpirationMillis) {
        this.secret = secret;
        this.accessTokenExpirationMillis = accessTokenExpirationMillis;
        this.refreshTokenExpirationMillis = refreshTokenExpirationMillis;
    }

    public String generateAccessToken(String username, String deviceId, long timestamp) {
        return generateToken(username, deviceId, timestamp, accessTokenExpirationMillis);
    }

    public String generateRefreshToken(String username, String deviceId, long timestamp) {
        return generateToken(username, deviceId, timestamp, refreshTokenExpirationMillis);
    }

    public String getUsername(String token) {
        return decode(token).getClaim("username").asString();
    }

    public String getDeviceId(String token) {
        return decode(token).getClaim("deviceId").asString();
    }

    public Long getTimestamp(String token) {
        return decode(token).getClaim("timestamp").asLong();
    }

    private String generateToken(String username, String deviceId, long timestamp, long expirationMillis) {
        Date now = new Date();
        return JWT.create()
                .withClaim("username", username)
                .withClaim("deviceId", deviceId)
                .withClaim("timestamp", timestamp)
                .withIssuedAt(now)
                .withExpiresAt(new Date(now.getTime() + expirationMillis))
                .sign(Algorithm.HMAC256(secret));
    }

    private DecodedJWT decode(String token) {
        return JWT.require(Algorithm.HMAC256(secret)).build().verify(token);
    }
}
