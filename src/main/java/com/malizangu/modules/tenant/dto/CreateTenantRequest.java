package com.malizangu.modules.tenant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTenantRequest(
        @NotBlank @Size(max = 255) String fullName,
        String email,
        String phone,
        String idType,
        String idNumber,
        String notes,
        String address,
        String city,
        String region,
        String emergencyContact
) {
}
