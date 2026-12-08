
package com.ledger.journal.application.port.out;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.ledger.journal.domain.JournalEntry;

public interface JournalEntryPersistencePort {

    JournalEntry save(
            UUID tenantId,
            String idempotencyKey,
            String requestHash,
            JournalEntry journalEntry
    );

    OffsetDateTime getPostedAt(UUID tenantId, UUID entryId);
}
