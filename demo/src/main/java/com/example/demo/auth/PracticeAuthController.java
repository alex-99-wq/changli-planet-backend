package com.example.demo.auth;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/practice/auth")
public class PracticeAuthController {

    private final PracticeAuthService practiceAuthService;

    public PracticeAuthController(PracticeAuthService practiceAuthService) {
        this.practiceAuthService = practiceAuthService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody PracticeLoginRequest request) {
        String accessToken = practiceAuthService.login(request.username(), request.password(), request.deviceId());
        return ResponseEntity.ok(Map.of("accessToken", accessToken));
    }
}
