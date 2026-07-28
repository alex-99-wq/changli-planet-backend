package com.example.demo.auth;

public interface RefreshTokenStore {

    void save(String username, String deviceId, String refreshToken);

    String find(String username, String deviceId);
}
