
package com.ledger.journal.application.port.out;

import com.ledger.journal.domain.JournalEntry;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JournalEntryQueryPort {

    JournalEntry findById(UUID tenantId, UUID entryId);

    Page<JournalEntry> findAll(
            UUID tenantId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    );
}
