package com.multitenant.repository;

import com.multitenant.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {

    Optional<Tenant> findByTenantIdentifier(String tenantIdentifier);

    Optional<Tenant> findByAdminEmail(String adminEmail);

    boolean existsByTenantIdentifier(String tenantIdentifier);

    boolean existsByAdminEmail(String adminEmail);
}
