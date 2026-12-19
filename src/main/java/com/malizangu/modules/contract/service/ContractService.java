package com.malizangu.modules.contract.service;

import com.malizangu.common.exception.ResourceNotFoundException;
import com.malizangu.modules.contract.domain.ContractStatus;
import com.malizangu.modules.contract.domain.TenancyContract;
import com.malizangu.modules.contract.dto.ContractResponse;
import com.malizangu.modules.contract.dto.CreateContractRequest;
import com.malizangu.modules.contract.repository.TenancyContractRepository;
import com.malizangu.modules.property.repository.PropertyRepository;
import com.malizangu.modules.tenant.repository.TenantRepository;
import com.malizangu.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class ContractService {

    private final TenancyContractRepository contractRepository;
    private final TenantRepository tenantRepository;
    private final PropertyRepository propertyRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public ContractResponse create(CreateContractRequest request) {
        UUID ownerId = currentUserService.requireUserId();
        UUID tenantId = request.tenantId();
        UUID propertyId = request.propertyId();

        if (!tenantRepository.existsByIdAndOwnerUserId(tenantId, ownerId)) {
            throw new ResourceNotFoundException("Tenant not found");
        }
        if (!propertyRepository.existsByIdAndOwnerUserId(propertyId, ownerId)) {
            throw new ResourceNotFoundException("Property not found");
        }

        TenancyContract c = new TenancyContract();
        c.setOwnerUserId(ownerId);
        c.setContractReference(generateReference());
        c.setTenantId(tenantId);
        c.setPropertyId(propertyId);
        if (request.unitId() != null) {
            c.setUnitId(request.unitId());
        }
        c.setStartDate(request.startDate());
        c.setEndDate(request.endDate());
        c.setMonthlyRent(request.monthlyRent());
        c.setSecurityDeposit(request.securityDeposit());
        c.setCurrency(request.currency() != null ? request.currency() : "TZS");
        if (request.paymentFrequency() != null) {
            c.setPaymentFrequency(request.paymentFrequency());
        }
        c.setTermsSummary(request.termsSummary());
        c.setStatus(ContractStatus.ACTIVE);
        contractRepository.save(c);
        return ContractResponse.from(c);
    }

    @Transactional(readOnly = true)
    public List<ContractResponse> listAll() {
        UUID ownerId = currentUserService.requireUserId();
        return contractRepository.findByOwnerUserIdOrderByCreatedAtDesc(ownerId).stream()
                .map(ContractResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ContractResponse get(UUID id) {
        UUID ownerId = currentUserService.requireUserId();
        return ContractResponse.from(contractRepository.findByIdAndOwnerUserId(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + id)));
    }

    @Transactional
    public ContractResponse attachDocument(UUID contractId, String publicId, String secureUrl) {
        UUID ownerId = currentUserService.requireUserId();
        TenancyContract c = contractRepository.findByIdAndOwnerUserId(contractId, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + contractId));
        c.setDocumentPublicId(publicId);
        c.setDocumentUrl(secureUrl);
        contractRepository.save(c);
        return ContractResponse.from(c);
    }

    private String generateReference() {
        String candidate;
        do {
            int n = ThreadLocalRandom.current().nextInt(100000, 999999);
            candidate = "CT-" + Year.now().getValue() + "-" + n;
        } while (contractRepository.existsByContractReference(candidate));
        return candidate;
    }
}
