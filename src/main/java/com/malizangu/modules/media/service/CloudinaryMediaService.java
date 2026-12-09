package com.malizangu.modules.media.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.malizangu.common.exception.BusinessException;
import com.malizangu.modules.media.dto.MediaUploadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloudinaryMediaService {

    private static final Set<String> IMAGE_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );
    private static final Set<String> VIDEO_TYPES = Set.of(
            "video/mp4", "video/webm", "video/quicktime"
    );
    private static final Set<String> DOC_TYPES = Set.of(
            "application/pdf", "image/jpeg", "image/png",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private final Cloudinary cloudinary;

    @Value("${malizangu.cloudinary.folder:malizangu}")
    private String folder;

    @Value("${malizangu.cloudinary.max-image-bytes:10485760}")
    private long maxImageBytes;

    @Value("${malizangu.cloudinary.max-video-bytes:104857600}")
    private long maxVideoBytes;

    public MediaUploadResponse uploadImage(MultipartFile file) {
        validate(file, IMAGE_TYPES, maxImageBytes, "image");
        return upload(file, "image");
    }

    public MediaUploadResponse uploadVideo(MultipartFile file) {
        validate(file, VIDEO_TYPES, maxVideoBytes, "video");
        return upload(file, "video");
    }

    public MediaUploadResponse uploadDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("File is required");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!DOC_TYPES.contains(contentType) && !contentType.startsWith("image/")) {
            throw new BusinessException("Unsupported document type: " + contentType);
        }
        if (file.getSize() > maxImageBytes * 5) {
            throw new BusinessException("Document exceeds max size");
        }
        String resourceType = contentType.startsWith("image/") ? "image" : "raw";
        return upload(file, resourceType);
    }

    public MediaUploadResponse uploadAuto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("File is required");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (IMAGE_TYPES.contains(contentType)) return uploadImage(file);
        if (VIDEO_TYPES.contains(contentType)) return uploadVideo(file);
        if (DOC_TYPES.contains(contentType) || "application/pdf".equals(contentType)) return uploadDocument(file);
        throw new BusinessException("Unsupported media type: " + contentType);
    }

    @SuppressWarnings("unchecked")
    public void delete(String publicId, String resourceType) {
        if (publicId == null || publicId.isBlank()) {
            throw new BusinessException("publicId is required");
        }
        try {
            String type = resourceType == null || resourceType.isBlank() ? "image" : resourceType;
            cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", type));
        } catch (IOException e) {
            throw new BusinessException("Failed to delete media: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private MediaUploadResponse upload(MultipartFile file, String resourceType) {
        try {
            Map<String, Object> options = ObjectUtils.asMap(
                    "resource_type", resourceType,
                    "overwrite", false,
                    "folder", folder + "/" + resourceType
            );
            Map<String, Object> result = cloudinary.uploader().upload(file.getBytes(), options);
            return new MediaUploadResponse(
                    stringVal(result.get("public_id")),
                    stringVal(result.get("url")),
                    stringVal(result.get("secure_url")),
                    stringVal(result.get("resource_type")),
                    stringVal(result.get("format")),
                    longVal(result.get("bytes")),
                    intVal(result.get("width")),
                    intVal(result.get("height")),
                    doubleVal(result.get("duration"))
            );
        } catch (IOException e) {
            throw new BusinessException("Upload failed: " + e.getMessage());
        }
    }

    private void validate(MultipartFile file, Set<String> allowed, long maxBytes, String kind) {
        if (file == null || file.isEmpty()) throw new BusinessException("File is required");
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!allowed.contains(contentType)) throw new BusinessException("Invalid " + kind + " type: " + contentType);
        if (file.getSize() > maxBytes) throw new BusinessException(kind + " exceeds max size of " + maxBytes + " bytes");
    }

    private static String stringVal(Object o) { return o == null ? null : String.valueOf(o); }
    private static Long longVal(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) return n.longValue();
        try { return Long.parseLong(String.valueOf(o)); } catch (NumberFormatException e) { return null; }
    }
    private static Integer intVal(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) return n.intValue();
        try { return Integer.parseInt(String.valueOf(o)); } catch (NumberFormatException e) { return null; }
    }
    private static Double doubleVal(Object o) {
        if (o == null) return null;
        if (o instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(String.valueOf(o)); } catch (NumberFormatException e) { return null; }
    }
}
