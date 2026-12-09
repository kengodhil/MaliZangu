package com.malizangu.modules.tenant.dto;

import com.malizangu.modules.tenant.domain.Tenant;
import com.malizangu.modules.tenant.domain.TenantStatus;

import java.time.Instant;
import java.util.UUID;

public record TenantResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        String idType,
        String idNumber,
        TenantStatus status,
        String notes,
        String address,
        String city,
        String region,
        String emergencyContact,
        Instant createdAt
) {
    public static TenantResponse from(Tenant t) {
        return new TenantResponse(
                t.getId(), t.getFullName(), t.getEmail(), t.getPhone(),
                t.getIdType(), t.getIdNumber(), t.getStatus(), t.getNotes(),
                t.getAddress(), t.getCity(), t.getRegion(), t.getEmergencyContact(),
                t.getCreatedAt()
        );
    }
}
