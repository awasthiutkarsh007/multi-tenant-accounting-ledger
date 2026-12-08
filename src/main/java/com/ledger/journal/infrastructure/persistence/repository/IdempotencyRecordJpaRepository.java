package com.ledger.journal.infrastructure.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ledger.journal.infrastructure.persistence.entity.IdempotencyRecordEntity;

public interface IdempotencyRecordJpaRepository
        extends JpaRepository<IdempotencyRecordEntity, UUID> {

    Optional<IdempotencyRecordEntity> findByTenantIdAndIdempotencyKey(
            UUID tenantId,
            String idempotencyKey
    );
}
