package com.malizangu.modules.property.repository;

import com.malizangu.modules.property.domain.PropertyMedia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PropertyMediaRepository extends JpaRepository<PropertyMedia, UUID> {
    List<PropertyMedia> findByPropertyIdOrderBySortOrderAsc(UUID propertyId);
}
