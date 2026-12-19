package com.malizangu.modules.contract.repository;

import com.malizangu.modules.contract.domain.TenancyContract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenancyContractRepository extends JpaRepository<TenancyContract, UUID> {
    boolean existsByContractReference(String ref);
    List<TenancyContract> findByTenantId(UUID tenantId);
    List<TenancyContract> findByPropertyId(UUID propertyId);
    List<TenancyContract> findByOwnerUserIdOrderByCreatedAtDesc(UUID ownerUserId);
    Optional<TenancyContract> findByIdAndOwnerUserId(UUID id, UUID ownerUserId);
}
