
package com.ledger.journal.infrastructure.persistence.adapter;

import com.ledger.journal.application.port.out.JournalEntryQueryPort;
import com.ledger.journal.domain.JournalEntry;
import com.ledger.journal.domain.JournalLine;
import com.ledger.journal.infrastructure.persistence.entity.JournalEntryEntity;
import com.ledger.journal.infrastructure.persistence.repository.JournalEntryJpaRepository;
import com.ledger.journal.infrastructure.persistence.repository.JournalLineJpaRepository;
import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.ledger.tenant.infrastructure.TenantSession;

import java.util.List;
import java.util.UUID;

@Repository
public class JournalEntryQueryAdapter implements JournalEntryQueryPort {

    private final JournalEntryJpaRepository journalEntryRepository;
    private final JournalLineJpaRepository journalLineRepository;
    private final TenantSession tenantSession;

    public JournalEntryQueryAdapter(
            JournalEntryJpaRepository journalEntryRepository,
            JournalLineJpaRepository journalLineRepository,
            TenantSession tenantSession
            
    ) {
        this.journalEntryRepository = journalEntryRepository;
        this.journalLineRepository = journalLineRepository;
        this.tenantSession = tenantSession;
    }

    @Override
    @Transactional(readOnly = true)
    public JournalEntry findById(UUID tenantId, UUID entryId) {

          tenantSession.setTenant(tenantId);

        JournalEntryEntity entry = journalEntryRepository
                .findByIdAndTenantId(entryId, tenantId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Journal entry not found: " + entryId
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
public Page<JournalEntry> findAll(
        UUID tenantId,
        LocalDate from,
        LocalDate to,
        Pageable pageable
) {

    tenantSession.setTenant(tenantId);
    Page<JournalEntryEntity> entries;

    if (from != null && to != null) {
        entries = journalEntryRepository
                .findByTenantIdAndEntryDateGreaterThanEqualAndEntryDateLessThanEqual(
                        tenantId, from, to, pageable
                );

    } else if (from != null) {
        entries = journalEntryRepository
                .findByTenantIdAndEntryDateGreaterThanEqual(
                        tenantId, from, pageable
                );

    } else if (to != null) {
        entries = journalEntryRepository
                .findByTenantIdAndEntryDateLessThanEqual(
                        tenantId, to, pageable
                );

    } else {
        entries = journalEntryRepository
                .findByTenantId(tenantId, pageable);
    }

    return entries.map(entry -> {

        List<JournalLine> lines = journalLineRepository
                .findByJournalEntryIdAndTenantIdOrderByLineNumberAsc(
                        entry.getId(),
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
    });
}
}
