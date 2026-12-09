package com.malizangu.modules.contract.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateContractRequest(
        @NotNull UUID tenantId,
        @NotNull UUID propertyId,
        UUID unitId,
        @NotNull LocalDate startDate,
        LocalDate endDate,
        @NotNull BigDecimal monthlyRent,
        BigDecimal securityDeposit,
        String currency,
        String paymentFrequency,
        String termsSummary,
        String documentPublicId,
        String documentUrl
) {
}
