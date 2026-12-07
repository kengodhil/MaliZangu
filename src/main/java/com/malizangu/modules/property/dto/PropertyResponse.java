package com.malizangu.modules.property.dto;

import com.malizangu.modules.property.domain.Property;
import com.malizangu.modules.property.domain.PropertyCategory;
import com.malizangu.modules.property.domain.PropertyStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PropertyResponse(
        UUID id,
        String referenceNumber,
        String name,
        String description,
        PropertyCategory category,
        String region,
        String district,
        String ward,
        String street,
        String physicalAddress,
        Double latitude,
        Double longitude,
        BigDecimal sizeValue,
        String sizeUnit,
        PropertyStatus status,
        Instant registeredAt,
        Instant createdAt
) {
    public static PropertyResponse from(Property p) {
        return new PropertyResponse(
                p.getId(),
                p.getReferenceNumber(),
                p.getName(),
                p.getDescription(),
                p.getCategory(),
                p.getRegion(),
                p.getDistrict(),
                p.getWard(),
                p.getStreet(),
                p.getPhysicalAddress(),
                p.getLatitude(),
                p.getLongitude(),
                p.getSizeValue(),
                p.getSizeUnit(),
                p.getStatus(),
                p.getRegisteredAt(),
                p.getCreatedAt()
        );
    }
}
