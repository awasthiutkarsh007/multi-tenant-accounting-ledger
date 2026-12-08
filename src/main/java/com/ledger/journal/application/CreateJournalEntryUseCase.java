
package com.ledger.journal.application;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.ledger.journal.application.port.out.JournalEntryPersistencePort;
import com.ledger.journal.domain.JournalEntry;

public class CreateJournalEntryUseCase {

    private final JournalEntryPersistencePort persistencePort;
    private final JournalEntryRequestHasher requestHasher;

    public CreateJournalEntryUseCase(
            JournalEntryPersistencePort persistencePort,
            JournalEntryRequestHasher requestHasher
    ) {
        this.persistencePort = persistencePort;
        this.requestHasher = requestHasher;
    }

    public JournalEntry execute(
            CreateJournalEntryCommand command,
            String idempotencyKey
    ) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key header is required"
            );
        }

        if (idempotencyKey.length() > 255) {
            throw new IllegalArgumentException(
                    "Idempotency-Key cannot exceed 255 characters"
            );
        }

        String requestHash = requestHasher.hash(command);

        JournalEntry journalEntry = new JournalEntry(
                UUID.randomUUID(),
                command.entryDate(),
                command.description(),
                command.lines(),
                null
        );

        return persistencePort.save(
                command.tenantId(),
                idempotencyKey,
                requestHash,
                journalEntry
        );
    }

    public OffsetDateTime getPostedAt(UUID tenantId, UUID entryId) {
        return persistencePort.getPostedAt(tenantId, entryId);
    }
}
