package com.malizangu.modules.media.dto;

public record MediaUploadResponse(
        String publicId,
        String url,
        String secureUrl,
        String resourceType,
        String format,
        Long bytes,
        Integer width,
        Integer height,
        Double duration
) {
}
