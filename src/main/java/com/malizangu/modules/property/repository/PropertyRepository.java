package com.malizangu.modules.property.repository;

import com.malizangu.modules.property.domain.Property;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PropertyRepository extends JpaRepository<Property, UUID> {
    Optional<Property> findByReferenceNumber(String referenceNumber);
    boolean existsByReferenceNumber(String referenceNumber);
    List<Property> findByRegionIgnoreCase(String region);
    List<Property> findByDistrictIgnoreCase(String district);

    List<Property> findByOwnerUserIdOrderByCreatedAtDesc(UUID ownerUserId);
    List<Property> findByOwnerUserIdAndRegionIgnoreCase(UUID ownerUserId, String region);
    Optional<Property> findByIdAndOwnerUserId(UUID id, UUID ownerUserId);
    boolean existsByIdAndOwnerUserId(UUID id, UUID ownerUserId);
}
