package com.malizangu.modules.property.service;

import com.malizangu.common.exception.ResourceNotFoundException;
import com.malizangu.modules.media.dto.MediaUploadResponse;
import com.malizangu.modules.media.service.CloudinaryMediaService;
import com.malizangu.modules.property.domain.Property;
import com.malizangu.modules.property.domain.PropertyMedia;
import com.malizangu.modules.property.domain.PropertyStatus;
import com.malizangu.modules.property.dto.CreatePropertyRequest;
import com.malizangu.modules.property.dto.PropertyMediaResponse;
import com.malizangu.modules.property.dto.PropertyResponse;
import com.malizangu.modules.property.repository.PropertyMediaRepository;
import com.malizangu.modules.property.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final PropertyMediaRepository mediaRepository;
    private final CloudinaryMediaService mediaService;

    @Transactional
    public PropertyResponse create(CreatePropertyRequest request) {
        Property property = new Property();
        property.setReferenceNumber(generateReference());
        property.setName(request.name().trim());
        property.setDescription(request.description());
        property.setCategory(request.category());
        property.setCity(request.city());
        property.setRegion(request.region());
        property.setDistrict(request.district());
        property.setWard(request.ward());
        property.setStreet(request.street());
        property.setRoad(request.road());
        property.setPhysicalAddress(request.physicalAddress());
        property.setLatitude(request.latitude());
        property.setLongitude(request.longitude());
        property.setSizeValue(request.sizeValue());
        property.setSizeUnit(request.sizeUnit() != null ? request.sizeUnit() : "SQM");
        property.setStatus(PropertyStatus.ACTIVE);
        property.setRegisteredAt(Instant.now());
        propertyRepository.save(property);
        return toResponse(property);
    }

    @Transactional
    public PropertyMediaResponse attachUploadedMedia(UUID propertyId, MediaUploadResponse uploaded, String mediaType, String caption) {
        if (!propertyRepository.existsById(propertyId)) {
            throw new ResourceNotFoundException("Property not found: " + propertyId);
        }
        PropertyMedia m = new PropertyMedia();
        m.setPropertyId(propertyId);
        m.setCloudinaryId(uploaded.publicId());
        m.setUrl(uploaded.url());
        m.setSecureUrl(uploaded.secureUrl());
        m.setMediaType(mediaType != null ? mediaType : "IMAGE");
        m.setCaption(caption);
        m.setSortOrder(0);
        mediaRepository.save(m);
        return PropertyMediaResponse.from(m);
    }

    @Transactional
    public PropertyMediaResponse uploadAndAttach(UUID propertyId, MultipartFile file, String kind, String caption) {
        MediaUploadResponse uploaded = "video".equalsIgnoreCase(kind)
                ? mediaService.uploadVideo(file)
                : mediaService.uploadImage(file);
        String type = "video".equalsIgnoreCase(kind) ? "VIDEO" : "IMAGE";
        return attachUploadedMedia(propertyId, uploaded, type, caption);
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> listAll() {
        return propertyRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PropertyResponse getById(UUID id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found: " + id));
        return toResponse(property);
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> listByRegion(String region) {
        return propertyRepository.findByRegionIgnoreCase(region).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public String toGeoJsonFeatureCollection() {
        List<Property> withCoords = propertyRepository.findAll().stream()
                .filter(p -> p.getLatitude() != null && p.getLongitude() != null)
                .toList();

        StringBuilder features = new StringBuilder();
        for (int i = 0; i < withCoords.size(); i++) {
            Property p = withCoords.get(i);
            if (i > 0) features.append(',');
            String size = p.getSizeValue() != null
                    ? p.getSizeValue().toPlainString() + " " + nullToEmpty(p.getSizeUnit())
                    : "";
            features.append("""
                    {"type":"Feature","geometry":{"type":"Point","coordinates":[%s,%s]},"properties":{"id":"%s","referenceNumber":"%s","name":"%s","category":"%s","status":"%s","city":"%s","region":"%s","district":"%s","ward":"%s","street":"%s","road":"%s","physicalAddress":"%s","size":"%s"}}
                    """.formatted(
                    p.getLongitude(),
                    p.getLatitude(),
                    p.getId(),
                    escape(p.getReferenceNumber()),
                    escape(p.getName()),
                    p.getCategory(),
                    p.getStatus(),
                    escape(nullToEmpty(p.getCity())),
                    escape(nullToEmpty(p.getRegion())),
                    escape(nullToEmpty(p.getDistrict())),
                    escape(nullToEmpty(p.getWard())),
                    escape(nullToEmpty(p.getStreet())),
                    escape(nullToEmpty(p.getRoad())),
                    escape(nullToEmpty(p.getPhysicalAddress())),
                    escape(size)
            ).trim());
        }
        return "{\"type\":\"FeatureCollection\",\"features\":[" + features + "]}";
    }

    private PropertyResponse toResponse(Property p) {
        List<PropertyMediaResponse> media = mediaRepository.findByPropertyIdOrderBySortOrderAsc(p.getId())
                .stream().map(PropertyMediaResponse::from).toList();
        return PropertyResponse.from(p, media);
    }

    private String generateReference() {
        String candidate;
        do {
            int n = ThreadLocalRandom.current().nextInt(100000, 999999);
            candidate = "MZ-" + Year.now().getValue() + "-" + n;
        } while (propertyRepository.existsByReferenceNumber(candidate));
        return candidate;
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
