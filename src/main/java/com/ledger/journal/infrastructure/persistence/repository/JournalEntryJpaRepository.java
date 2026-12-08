
package com.ledger.journal.infrastructure.persistence.repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ledger.journal.infrastructure.persistence.entity.JournalEntryEntity;

public interface JournalEntryJpaRepository
        extends JpaRepository<JournalEntryEntity, UUID> {

    Optional<JournalEntryEntity> findByIdAndTenantId(
            UUID id,
            UUID tenantId
    );

    Page<JournalEntryEntity> findByTenantIdAndEntryDateGreaterThanEqualAndEntryDateLessThanEqual(
            UUID tenantId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    );

    Page<JournalEntryEntity> findByTenantIdAndEntryDateGreaterThanEqual(
            UUID tenantId,
            LocalDate from,
            Pageable pageable
    );

    Page<JournalEntryEntity> findByTenantIdAndEntryDateLessThanEqual(
            UUID tenantId,
            LocalDate to,
            Pageable pageable
    );

    Page<JournalEntryEntity> findByTenantId(
            UUID tenantId,
            Pageable pageable
    );

    boolean existsByTenantIdAndReversalOfEntryId(
        UUID tenantId,
        UUID reversalOfEntryId
);
}
