package com.malizangu.modules.auth.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Size(min = 2, max = 255) String fullName,
        @Size(max = 50) String phone
) {
}
