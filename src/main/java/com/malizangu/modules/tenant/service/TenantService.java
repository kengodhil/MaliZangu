package com.malizangu.modules.tenant.service;

import com.malizangu.common.exception.ResourceNotFoundException;
import com.malizangu.modules.tenant.domain.Tenant;
import com.malizangu.modules.tenant.domain.TenantStatus;
import com.malizangu.modules.tenant.dto.CreateTenantRequest;
import com.malizangu.modules.tenant.dto.TenantResponse;
import com.malizangu.modules.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    @Transactional
    public TenantResponse create(CreateTenantRequest request) {
        Tenant t = new Tenant();
        t.setFullName(request.fullName().trim());
        t.setEmail(request.email());
        t.setPhone(request.phone());
        t.setIdType(request.idType());
        t.setIdNumber(request.idNumber());
        t.setNotes(request.notes());
        t.setAddress(request.address());
        t.setCity(request.city());
        t.setRegion(request.region());
        t.setEmergencyContact(request.emergencyContact());
        t.setStatus(TenantStatus.ACTIVE);
        tenantRepository.save(t);
        return TenantResponse.from(t);
    }

    @Transactional(readOnly = true)
    public List<TenantResponse> listAll() {
        return tenantRepository.findAll().stream().map(TenantResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TenantResponse get(UUID id) {
        return TenantResponse.from(tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found: " + id)));
    }
}
