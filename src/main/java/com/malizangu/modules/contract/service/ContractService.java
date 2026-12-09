package com.malizangu.modules.contract.service;

import com.malizangu.common.exception.ResourceNotFoundException;
import com.malizangu.modules.contract.domain.ContractStatus;
import com.malizangu.modules.contract.domain.TenancyContract;
import com.malizangu.modules.contract.dto.ContractResponse;
import com.malizangu.modules.contract.dto.CreateContractRequest;
import com.malizangu.modules.contract.repository.TenancyContractRepository;
import com.malizangu.modules.property.repository.PropertyRepository;
import com.malizangu.modules.tenant.repository.TenantRepository;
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

    @Transactional
    public ContractResponse create(CreateContractRequest request) {
        if (!tenantRepository.existsById(request.tenantId())) {
            throw new ResourceNotFoundException("Tenant not found: " + request.tenantId());
        }
        if (!propertyRepository.existsById(request.propertyId())) {
            throw new ResourceNotFoundException("Property not found: " + request.propertyId());
        }

        TenancyContract c = new TenancyContract();
        c.setContractReference(generateRef());
        c.setTenantId(request.tenantId());
        c.setPropertyId(request.propertyId());
        c.setUnitId(request.unitId());
        c.setStartDate(request.startDate());
        c.setEndDate(request.endDate());
        c.setMonthlyRent(request.monthlyRent());
        c.setSecurityDeposit(request.securityDeposit());
        c.setCurrency(request.currency() != null ? request.currency() : "TZS");
        c.setPaymentFrequency(request.paymentFrequency() != null ? request.paymentFrequency() : "MONTHLY");
        c.setTermsSummary(request.termsSummary());
        c.setDocumentPublicId(request.documentPublicId());
        c.setDocumentUrl(request.documentUrl());
        c.setStatus(ContractStatus.ACTIVE);
        contractRepository.save(c);
        return ContractResponse.from(c);
    }

    @Transactional
    public ContractResponse attachDocument(UUID contractId, String publicId, String url) {
        TenancyContract c = contractRepository.findById(contractId)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + contractId));
        c.setDocumentPublicId(publicId);
        c.setDocumentUrl(url);
        return ContractResponse.from(c);
    }

    @Transactional(readOnly = true)
    public List<ContractResponse> listAll() {
        return contractRepository.findAll().stream().map(ContractResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ContractResponse get(UUID id) {
        return ContractResponse.from(contractRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract not found: " + id)));
    }

    private String generateRef() {
        String candidate;
        do {
            int n = ThreadLocalRandom.current().nextInt(100000, 999999);
            candidate = "CTR-" + Year.now().getValue() + "-" + n;
        } while (contractRepository.existsByContractReference(candidate));
        return candidate;
    }
}
