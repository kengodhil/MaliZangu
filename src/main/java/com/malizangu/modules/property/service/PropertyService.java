package com.malizangu.modules.property.service;

import com.malizangu.common.exception.ResourceNotFoundException;
import com.malizangu.modules.property.domain.Property;
import com.malizangu.modules.property.domain.PropertyStatus;
import com.malizangu.modules.property.dto.CreatePropertyRequest;
import com.malizangu.modules.property.dto.PropertyResponse;
import com.malizangu.modules.property.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;

    @Transactional
    public PropertyResponse create(CreatePropertyRequest request) {
        Property property = new Property();
        property.setReferenceNumber(generateReference());
        property.setName(request.name().trim());
        property.setDescription(request.description());
        property.setCategory(request.category());
        property.setRegion(request.region());
        property.setDistrict(request.district());
        property.setWard(request.ward());
        property.setStreet(request.street());
        property.setPhysicalAddress(request.physicalAddress());
        property.setLatitude(request.latitude());
        property.setLongitude(request.longitude());
        property.setSizeValue(request.sizeValue());
        property.setSizeUnit(request.sizeUnit() != null ? request.sizeUnit() : "SQM");
        property.setStatus(PropertyStatus.ACTIVE);
        property.setRegisteredAt(Instant.now());

        propertyRepository.save(property);
        return PropertyResponse.from(property);
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> listAll() {
        return propertyRepository.findAll().stream().map(PropertyResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PropertyResponse getById(UUID id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found: " + id));
        return PropertyResponse.from(property);
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> listByRegion(String region) {
        return propertyRepository.findByRegionIgnoreCase(region).stream()
                .map(PropertyResponse::from)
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
            features.append("""
                    {"type":"Feature","geometry":{"type":"Point","coordinates":[%s,%s]},"properties":{"id":"%s","referenceNumber":"%s","name":"%s","category":"%s","status":"%s","region":"%s","district":"%s"}}
                    """.formatted(
                    p.getLongitude(),
                    p.getLatitude(),
                    p.getId(),
                    escape(p.getReferenceNumber()),
                    escape(p.getName()),
                    p.getCategory(),
                    p.getStatus(),
                    escape(nullToEmpty(p.getRegion())),
                    escape(nullToEmpty(p.getDistrict()))
            ).trim());
        }
        return "{\"type\":\"FeatureCollection\",\"features\":[" + features + "]}";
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
