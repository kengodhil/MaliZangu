package com.malizangu.modules.property.domain;

import com.malizangu.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "properties")
@Getter
@Setter
public class Property extends BaseEntity {

    @Column(name = "reference_number", nullable = false, unique = true, length = 50)
    private String referenceNumber;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private PropertyCategory category;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String region;

    @Column(length = 100)
    private String district;

    @Column(length = 100)
    private String ward;

    @Column(length = 255)
    private String street;

    @Column(length = 255)
    private String road;

    @Column(name = "physical_address", columnDefinition = "TEXT")
    private String physicalAddress;

    private Double latitude;
    private Double longitude;

    @Column(name = "size_value", precision = 14, scale = 2)
    private BigDecimal sizeValue;

    @Column(name = "size_unit", length = 20)
    private String sizeUnit = "SQM";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PropertyStatus status = PropertyStatus.ACTIVE;

    @Column(name = "registered_at", nullable = false)
    private Instant registeredAt = Instant.now();

    /** Account that owns this asset — isolation key for multi-user SaaS. */
    @Column(name = "owner_user_id")
    private UUID ownerUserId;
}
