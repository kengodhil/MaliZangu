package com.malizangu.modules.property.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "property_media")
@Getter
@Setter
public class PropertyMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "property_id")
    private UUID propertyId;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "cloudinary_id", nullable = false)
    private String cloudinaryId;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(name = "secure_url", length = 500)
    private String secureUrl;

    @Column(name = "media_type", nullable = false, length = 30)
    private String mediaType = "IMAGE";

    private String caption;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;

    @Column(name = "is_primary", nullable = false)
    private boolean primary = false;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }
}
