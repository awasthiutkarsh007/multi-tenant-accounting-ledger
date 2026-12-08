
package com.ledger.journal.infrastructure.persistence.adapter;

import com.ledger.journal.application.port.out.JournalEntryReversalPort;
import com.ledger.journal.domain.JournalEntry;
import com.ledger.journal.domain.JournalLine;
import com.ledger.journal.infrastructure.persistence.entity.JournalEntryEntity;
import com.ledger.journal.infrastructure.persistence.entity.JournalLineEntity;
import com.ledger.journal.infrastructure.persistence.repository.JournalEntryJpaRepository;
import com.ledger.journal.infrastructure.persistence.repository.JournalLineJpaRepository;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;
import com.ledger.tenant.infrastructure.TenantSession;

@Repository
public class PostgresJournalEntryReversalAdapter
        implements JournalEntryReversalPort {

    private final JournalEntryJpaRepository journalEntryRepository;
    private final JournalLineJpaRepository journalLineRepository;
    private final EntityManager entityManager;
    private final TenantSession tenantSession;

    public PostgresJournalEntryReversalAdapter(
            JournalEntryJpaRepository journalEntryRepository,
            JournalLineJpaRepository journalLineRepository,
            EntityManager entityManager,
            TenantSession tenantSession
    ) {
        this.journalEntryRepository = journalEntryRepository;
        this.journalLineRepository = journalLineRepository;
        this.entityManager = entityManager;
        this.tenantSession = tenantSession;
    }

    @Override
    @Transactional
    public JournalEntry reverse(
            UUID tenantId,
            UUID originalEntryId,
            LocalDate reversalDate
    ) {
         tenantSession.setTenant(tenantId);

        /*
         * Serialize reversal requests for the same original entry.
         * The transaction-level lock is released automatically
         * when the transaction commits or rolls back.
         */
        String lockKey = tenantId + ":reversal:" + originalEntryId;

        entityManager.createNativeQuery("""
                SELECT pg_advisory_xact_lock(
                    hashtextextended(:lockKey, 0)
                )
                """)
                .setParameter("lockKey", lockKey)
                .getSingleResult();

        /*
         * Retrieve the original entry using both its ID and tenant ID.
         */
        JournalEntryEntity originalEntity =
                journalEntryRepository
                        .findByIdAndTenantId(
                                originalEntryId,
                                tenantId
                        )
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Journal entry not found: " + originalEntryId
                        ));

        /*
         * A reversal entry cannot itself be reversed.
         */
        if (originalEntity.getReversalOfEntryId() != null) {
            throw new IllegalArgumentException(
                    "A reversal entry cannot be reversed"
            );
        }

        /*
         * Prevent a second reversal of the same original entry.
         */
        if (journalEntryRepository
                .existsByTenantIdAndReversalOfEntryId(
                        tenantId,
                        originalEntryId
                )) {

            throw new IllegalArgumentException(
                    "Journal entry has already been reversed"
            );
        }

        /*
         * Retrieve original journal lines.
         */
        List<JournalLine> originalLines =
                journalLineRepository
                        .findByJournalEntryIdAndTenantIdOrderByLineNumberAsc(
                                originalEntryId,
                                tenantId
                        )
                        .stream()
                        .map(line -> new JournalLine(
                                line.getAccountCode(),
                                line.getAmount(),
                                line.getDirection()
                        ))
                        .toList();

        /*
         * Domain logic creates a new entry with opposite directions.
         */
        JournalEntry originalEntry = new JournalEntry(
                originalEntity.getId(),
                originalEntity.getEntryDate(),
                originalEntity.getDescription(),
                originalLines,
                originalEntity.getReversalOfEntryId()
        );

        JournalEntry reversalEntry =
                originalEntry.reverse(reversalDate);

        /*
         * Persist the reversal header.
         */
        JournalEntryEntity reversalEntity =
                new JournalEntryEntity(
                        reversalEntry.id(),
                        tenantId,
                        reversalEntry.entryDate(),
                        reversalEntry.description(),
                        originalEntryId
                );

        JournalEntryEntity savedEntry =
                journalEntryRepository.saveAndFlush(reversalEntity);

        entityManager.refresh(savedEntry);

        /*
         * Persist the reversal lines.
         */
        List<JournalLineEntity> reversalLineEntities =
                IntStream.range(0, reversalEntry.lines().size())
                        .mapToObj(index -> {
                            JournalLine line =
                                    reversalEntry.lines().get(index);

                            return new JournalLineEntity(
                                    UUID.randomUUID(),
                                    tenantId,
                                    reversalEntry.id(),
                                    index + 1,
                                    line.accountCode(),
                                    line.amount(),
                                    line.direction()
                            );
                        })
                        .toList();

        journalLineRepository.saveAllAndFlush(
                reversalLineEntities
        );

        return reversalEntry;
    }
}
