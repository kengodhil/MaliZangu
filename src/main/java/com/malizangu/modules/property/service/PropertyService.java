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
import com.malizangu.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final PropertyMediaRepository mediaRepository;
    private final CloudinaryMediaService mediaService;
    private final CurrentUserService currentUserService;

    @Transactional
    public PropertyResponse create(CreatePropertyRequest request) {
        UUID ownerId = currentUserService.requireUserId();
        Property property = new Property();
        property.setOwnerUserId(ownerId);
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
        requireOwnedProperty(propertyId);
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
        UUID ownerId = currentUserService.requireUserId();
        return propertyRepository.findByOwnerUserIdOrderByCreatedAtDesc(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PropertyResponse getById(UUID id) {
        return toResponse(requireOwnedProperty(id));
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> listByRegion(String region) {
        UUID ownerId = currentUserService.requireUserId();
        return propertyRepository.findByOwnerUserIdAndRegionIgnoreCase(ownerId, region).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> toGeoJsonMap() {
        UUID ownerId = currentUserService.requireUserId();
        List<Property> withCoords = propertyRepository.findByOwnerUserIdOrderByCreatedAtDesc(ownerId).stream()
                .filter(p -> p.getLatitude() != null && p.getLongitude() != null)
                .toList();
        List<Map<String, Object>> features = new ArrayList<>();
        for (Property p : withCoords) {
            Map<String, Object> geometry = new HashMap<>();
            geometry.put("type", "Point");
            geometry.put("coordinates", List.of(p.getLongitude(), p.getLatitude()));

            Map<String, Object> props = new HashMap<>();
            props.put("id", p.getId() != null ? p.getId().toString() : null);
            props.put("referenceNumber", p.getReferenceNumber());
            props.put("name", p.getName());
            props.put("category", p.getCategory() != null ? p.getCategory().name() : null);
            props.put("status", p.getStatus() != null ? p.getStatus().name() : null);
            props.put("city", p.getCity());
            props.put("region", p.getRegion());
            props.put("district", p.getDistrict());
            props.put("ward", p.getWard());
            props.put("street", p.getStreet());
            props.put("road", p.getRoad());
            props.put("physicalAddress", p.getPhysicalAddress());
            String size = p.getSizeValue() != null
                    ? p.getSizeValue().toPlainString() + " " + nullToEmpty(p.getSizeUnit())
                    : "";
            props.put("size", size);

            Map<String, Object> feature = new HashMap<>();
            feature.put("type", "Feature");
            feature.put("geometry", geometry);
            feature.put("properties", props);
            features.add(feature);
        }
        Map<String, Object> collection = new HashMap<>();
        collection.put("type", "FeatureCollection");
        collection.put("features", features);
        return collection;
    }

    private Property requireOwnedProperty(UUID id) {
        UUID ownerId = currentUserService.requireUserId();
        return propertyRepository.findByIdAndOwnerUserId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found: " + id));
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

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
