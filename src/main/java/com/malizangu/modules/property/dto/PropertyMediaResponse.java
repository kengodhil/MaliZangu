package com.malizangu.modules.property.dto;

import com.malizangu.modules.property.domain.PropertyMedia;

import java.util.UUID;

public record PropertyMediaResponse(
        UUID id,
        String cloudinaryId,
        String url,
        String secureUrl,
        String mediaType,
        String caption,
        boolean primary
) {
    public static PropertyMediaResponse from(PropertyMedia m) {
        return new PropertyMediaResponse(
                m.getId(), m.getCloudinaryId(), m.getUrl(), m.getSecureUrl(),
                m.getMediaType(), m.getCaption(), m.isPrimary()
        );
    }
}
