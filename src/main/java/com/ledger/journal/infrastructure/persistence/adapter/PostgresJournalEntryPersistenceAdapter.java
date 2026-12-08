
package com.ledger.journal.infrastructure.persistence.adapter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ledger.journal.application.port.out.JournalEntryPersistencePort;
import com.ledger.journal.domain.JournalEntry;
import com.ledger.journal.domain.JournalLine;
import com.ledger.journal.infrastructure.persistence.entity.IdempotencyRecordEntity;
import com.ledger.journal.infrastructure.persistence.entity.JournalEntryEntity;
import com.ledger.journal.infrastructure.persistence.entity.JournalLineEntity;
import com.ledger.journal.infrastructure.persistence.repository.IdempotencyRecordJpaRepository;
import com.ledger.journal.infrastructure.persistence.repository.JournalEntryJpaRepository;
import com.ledger.journal.infrastructure.persistence.repository.JournalLineJpaRepository;
import com.ledger.journal.infrastructure.persistence.repository.TenantJpaRepository;
import com.ledger.tenant.infrastructure.TenantSession;
import jakarta.persistence.EntityManager;

@Repository
public class PostgresJournalEntryPersistenceAdapter
        implements JournalEntryPersistencePort {

    private final JournalEntryJpaRepository journalEntryRepository;
    private final JournalLineJpaRepository journalLineRepository;
    private final TenantJpaRepository tenantRepository;
    private final IdempotencyRecordJpaRepository idempotencyRepository;
    private final EntityManager entityManager;
    private final TenantSession tenantSession;

    public PostgresJournalEntryPersistenceAdapter(
            JournalEntryJpaRepository journalEntryRepository,
            JournalLineJpaRepository journalLineRepository,
            TenantJpaRepository tenantRepository,
            IdempotencyRecordJpaRepository idempotencyRepository,
            EntityManager entityManager,
            TenantSession tenantSession
    ) {
        this.journalEntryRepository = journalEntryRepository;
        this.journalLineRepository = journalLineRepository;
        this.tenantRepository = tenantRepository;
        this.idempotencyRepository = idempotencyRepository;
        this.entityManager = entityManager;
        this.tenantSession = tenantSession;
    }

    @Override
    @Transactional
    public JournalEntry save(
            UUID tenantId,
            String idempotencyKey,
            String requestHash,
            JournalEntry journalEntry
    ) {
        tenantSession.setTenant(tenantId);

        if (!tenantRepository.existsById(tenantId)) {
            throw new IllegalArgumentException(
                    "Tenant does not exist: " + tenantId
            );
        }

        /*
         * Serialize requests using the same tenant and idempotency key.
         * The transaction-level lock is automatically released when
         * this transaction commits or rolls back.
         */
        String lockKey = tenantId + ":" + idempotencyKey;

        entityManager.createNativeQuery("""
                SELECT pg_advisory_xact_lock(
                    hashtextextended(:lockKey, 0)
                )
                """)
                .setParameter("lockKey", lockKey)
                .getSingleResult();

        /*
         * Check for an existing request only after acquiring the lock.
         * A concurrent request with the same key must wait until the
         * first transaction finishes.
         */
        IdempotencyRecordEntity existing =
                idempotencyRepository
                        .findByTenantIdAndIdempotencyKey(
                                tenantId,
                                idempotencyKey
                        )
                        .orElse(null);

        if (existing != null) {

            if (!existing.getRequestHash().equals(requestHash)) {
                throw new IdempotencyConflictException(
                        "Idempotency key was already used with a different request"
                );
            }

            return loadExistingEntry(
                    tenantId,
                    existing.getJournalEntryId()
            );
        }

        /*
         * No previous request exists.
         * Save the journal entry first so its foreign key is available
         * when the idempotency record is inserted.
         */
        JournalEntryEntity entryEntity = new JournalEntryEntity(
                journalEntry.id(),
                tenantId,
                journalEntry.entryDate(),
                journalEntry.description(),
                journalEntry.reversalOfEntryId()
        );

        JournalEntryEntity savedEntry =
        journalEntryRepository.saveAndFlush(entryEntity);

/*
 * Refresh the managed entity to retrieve the database-generated
 * created_at timestamp.
 */
entityManager.refresh(savedEntry);

        List<JournalLineEntity> lineEntities =
                IntStream.range(0, journalEntry.lines().size())
                        .mapToObj(index -> {
                            JournalLine line = journalEntry.lines().get(index);

                            return new JournalLineEntity(
                                    UUID.randomUUID(),
                                    tenantId,
                                    journalEntry.id(),
                                    index + 1,
                                    line.accountCode(),
                                    line.amount(),
                                    line.direction()
                            );
                        })
                        .toList();

        journalLineRepository.saveAllAndFlush(lineEntities);

        /*
         * Store the idempotency record after the journal entry exists.
         * Both writes participate in the same database transaction.
         */
        IdempotencyRecordEntity idempotencyRecord =
                new IdempotencyRecordEntity(
                        UUID.randomUUID(),
                        tenantId,
                        idempotencyKey,
                        requestHash,
                        journalEntry.id()
                );

        idempotencyRepository.saveAndFlush(idempotencyRecord);

        return journalEntry;
    }

    private JournalEntry loadExistingEntry(
            UUID tenantId,
            UUID entryId
    ) {
        JournalEntryEntity entry = journalEntryRepository
                .findByIdAndTenantId(entryId, tenantId)
                .orElseThrow(() -> new IllegalStateException(
                        "Idempotency record references a missing journal entry"
                ));

        List<JournalLine> lines = journalLineRepository
                .findByJournalEntryIdAndTenantIdOrderByLineNumberAsc(
                        entryId,
                        tenantId
                )
                .stream()
                .map(line -> new JournalLine(
                        line.getAccountCode(),
                        line.getAmount(),
                        line.getDirection()
                ))
                .toList();

        return new JournalEntry(
                entry.getId(),
                entry.getEntryDate(),
                entry.getDescription(),
                lines,
                entry.getReversalOfEntryId()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public OffsetDateTime getPostedAt(UUID tenantId, UUID entryId) {
        tenantSession.setTenant(tenantId);

        return journalEntryRepository
                .findByIdAndTenantId(entryId, tenantId)
                .map(JournalEntryEntity::getCreatedAt)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Journal entry not found: " + entryId
                ));
    }
}
