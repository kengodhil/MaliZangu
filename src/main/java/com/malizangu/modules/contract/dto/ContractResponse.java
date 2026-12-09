package com.malizangu.modules.contract.dto;

import com.malizangu.modules.contract.domain.ContractStatus;
import com.malizangu.modules.contract.domain.TenancyContract;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ContractResponse(
        UUID id,
        String contractReference,
        UUID tenantId,
        UUID unitId,
        UUID propertyId,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal monthlyRent,
        BigDecimal securityDeposit,
        String currency,
        String paymentFrequency,
        ContractStatus status,
        String termsSummary,
        String documentPublicId,
        String documentUrl,
        Instant createdAt
) {
    public static ContractResponse from(TenancyContract c) {
        return new ContractResponse(
                c.getId(), c.getContractReference(), c.getTenantId(), c.getUnitId(),
                c.getPropertyId(), c.getStartDate(), c.getEndDate(), c.getMonthlyRent(),
                c.getSecurityDeposit(), c.getCurrency(), c.getPaymentFrequency(),
                c.getStatus(), c.getTermsSummary(), c.getDocumentPublicId(),
                c.getDocumentUrl(), c.getCreatedAt()
        );
    }
}
