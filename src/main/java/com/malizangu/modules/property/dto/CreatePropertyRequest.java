package com.malizangu.modules.property.dto;

import com.malizangu.modules.property.domain.PropertyCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record CreatePropertyRequest(
        @NotBlank @Size(max = 255) String name,
        String description,
        @NotNull PropertyCategory category,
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
        List<String> imagePublicIds,
        List<String> videoPublicIds
) {
}
