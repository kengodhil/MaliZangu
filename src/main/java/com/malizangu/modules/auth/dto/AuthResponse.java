package com.malizangu.modules.auth.dto;

import java.util.List;
import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String tokenType,
        UUID userId,
        String email,
        String fullName,
        List<String> roles
) {
    public static AuthResponse bearer(String token, UUID userId, String email, String fullName, List<String> roles) {
        return new AuthResponse(token, "Bearer", userId, email, fullName, roles);
    }
}
