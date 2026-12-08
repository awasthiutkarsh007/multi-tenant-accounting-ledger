
package com.ledger.tenant.infrastructure;

import java.util.UUID;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Component;

@Component
public class TenantSession {

    private final EntityManager entityManager;

    public TenantSession(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public void setTenant(UUID tenantId) {

        if (tenantId == null) {
            throw new IllegalArgumentException(
                    "Tenant ID is required"
            );
        }

        entityManager.createNativeQuery(
                "SELECT set_config('app.current_tenant', :tenantId, true)"
        )
        .setParameter("tenantId", tenantId.toString())
        .getSingleResult();
    }
}
