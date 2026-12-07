package com.malizangu.modules.auth.dto;

import java.util.List;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String email,
        String fullName,
        String phone,
        String status,
        boolean emailVerified,
        List<String> roles
) {
}
