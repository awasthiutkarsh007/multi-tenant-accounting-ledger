
package com.ledger.journal.application;

import com.ledger.journal.application.port.out.JournalEntryQueryPort;
import com.ledger.journal.domain.JournalEntry;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public class GetJournalEntryUseCase {

    private final JournalEntryQueryPort queryPort;

    public GetJournalEntryUseCase(JournalEntryQueryPort queryPort) {
        this.queryPort = queryPort;
    }

    public JournalEntry execute(UUID tenantId, UUID entryId) {

        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID is required");
        }

        if (entryId == null) {
            throw new IllegalArgumentException("Journal entry ID is required");
        }

        return queryPort.findById(tenantId, entryId);
    }

    public Page<JournalEntry> execute(
            UUID tenantId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    ) {

        if (tenantId == null) {
            throw new IllegalArgumentException("Tenant ID is required");
        }

        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "From date cannot be after to date"
            );
        }

        if (pageable == null) {
            throw new IllegalArgumentException("Pagination is required");
        }

        if (pageable.getPageSize() > 100) {
            throw new IllegalArgumentException(
                    "Page size cannot exceed 100"
            );
        }

        return queryPort.findAll(
                tenantId,
                from,
                to,
                pageable
        );
    }
}
