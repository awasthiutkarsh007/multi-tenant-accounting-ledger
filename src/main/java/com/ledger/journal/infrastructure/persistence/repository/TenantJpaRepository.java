
package com.ledger.journal.infrastructure.persistence.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ledger.journal.infrastructure.persistence.entity.TenantEntity;

public interface TenantJpaRepository
        extends JpaRepository<TenantEntity, UUID> {
}
