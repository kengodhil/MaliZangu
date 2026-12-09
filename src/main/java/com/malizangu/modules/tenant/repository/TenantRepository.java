package com.malizangu.modules.tenant.repository;

import com.malizangu.modules.tenant.domain.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    List<Tenant> findByFullNameContainingIgnoreCase(String name);
}
