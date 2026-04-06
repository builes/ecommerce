package com.example.app.dto.response;

import java.util.Set;

public record LoginResponse(
        Long userId,
        String token,
        String type,
        String username,
        String email,
        Set<String> roles
) {
    public LoginResponse(Long userId, String token, String username, String email, Set<String> roles) {
        this(userId, token, "Bearer", username, email, roles);
    }
}
