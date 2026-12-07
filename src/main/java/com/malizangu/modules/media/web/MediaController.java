package com.malizangu.modules.media.web;

import com.malizangu.common.api.ApiResponse;
import com.malizangu.modules.media.dto.MediaUploadResponse;
import com.malizangu.modules.media.service.CloudinaryMediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/media")
@RequiredArgsConstructor
@Tag(name = "Media (Cloudinary)")
public class MediaController {

    private final CloudinaryMediaService mediaService;

    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload property image to Cloudinary CDN")
    public ApiResponse<MediaUploadResponse> uploadImage(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("Image uploaded", mediaService.uploadImage(file));
    }

    @PostMapping(value = "/videos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload property video to Cloudinary CDN")
    public ApiResponse<MediaUploadResponse> uploadVideo(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("Video uploaded", mediaService.uploadVideo(file));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload image or video (auto-detect type)")
    public ApiResponse<MediaUploadResponse> uploadAuto(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok("Media uploaded", mediaService.uploadAuto(file));
    }

    @DeleteMapping
    @Operation(summary = "Delete media from Cloudinary by publicId")
    public ApiResponse<Void> delete(
            @RequestParam String publicId,
            @RequestParam(defaultValue = "image") String resourceType
    ) {
        mediaService.delete(publicId, resourceType);
        return ApiResponse.ok("Media deleted", null);
    }
}
