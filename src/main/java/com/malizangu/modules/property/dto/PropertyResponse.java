package com.malizangu.modules.property.dto;

import com.malizangu.modules.property.domain.Property;
import com.malizangu.modules.property.domain.PropertyCategory;
import com.malizangu.modules.property.domain.PropertyStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PropertyResponse(
        UUID id,
        String referenceNumber,
        String name,
        String description,
        PropertyCategory category,
        String city,
        String region,
        String district,
        String ward,
        String street,
        String road,
        String physicalAddress,
        Double latitude,
        Double longitude,
        BigDecimal sizeValue,
        String sizeUnit,
        PropertyStatus status,
        Instant registeredAt,
        Instant createdAt,
        List<PropertyMediaResponse> media
) {
    public static PropertyResponse from(Property p) {
        return from(p, List.of());
    }

    public static PropertyResponse from(Property p, List<PropertyMediaResponse> media) {
        return new PropertyResponse(
                p.getId(),
                p.getReferenceNumber(),
                p.getName(),
                p.getDescription(),
                p.getCategory(),
                p.getCity(),
                p.getRegion(),
                p.getDistrict(),
                p.getWard(),
                p.getStreet(),
                p.getRoad(),
                p.getPhysicalAddress(),
                p.getLatitude(),
                p.getLongitude(),
                p.getSizeValue(),
                p.getSizeUnit(),
                p.getStatus(),
                p.getRegisteredAt(),
                p.getCreatedAt(),
                media
        );
    }
}
