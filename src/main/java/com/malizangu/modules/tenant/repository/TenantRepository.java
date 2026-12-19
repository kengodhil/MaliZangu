package com.malizangu.modules.tenant.repository;

import com.malizangu.modules.tenant.domain.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    List<Tenant> findByFullNameContainingIgnoreCase(String name);
    List<Tenant> findByOwnerUserIdOrderByCreatedAtDesc(UUID ownerUserId);
    Optional<Tenant> findByIdAndOwnerUserId(UUID id, UUID ownerUserId);
    boolean existsByIdAndOwnerUserId(UUID id, UUID ownerUserId);
}
