package com.malizangu.modules.contract.domain;

import com.malizangu.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "tenancy_contracts")
@Getter
@Setter
public class TenancyContract extends BaseEntity {

    @Column(name = "contract_reference", nullable = false, unique = true, length = 50)
    private String contractReference;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "unit_id")
    private UUID unitId;

    @Column(name = "property_id", nullable = false)
    private UUID propertyId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "monthly_rent", nullable = false, precision = 14, scale = 2)
    private BigDecimal monthlyRent;

    @Column(name = "security_deposit", precision = 14, scale = 2)
    private BigDecimal securityDeposit;

    @Column(nullable = false, length = 3)
    private String currency = "TZS";

    @Column(name = "payment_frequency", nullable = false, length = 30)
    private String paymentFrequency = "MONTHLY";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ContractStatus status = ContractStatus.ACTIVE;

    @Column(name = "terms_summary", columnDefinition = "TEXT")
    private String termsSummary;

    @Column(name = "document_public_id", length = 255)
    private String documentPublicId;

    @Column(name = "document_url", length = 500)
    private String documentUrl;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;
}
