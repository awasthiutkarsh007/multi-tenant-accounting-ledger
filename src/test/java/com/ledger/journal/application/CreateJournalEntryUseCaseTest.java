
package com.ledger.journal.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ledger.journal.application.port.out.JournalEntryPersistencePort;
import com.ledger.journal.domain.EntryDirection;
import com.ledger.journal.domain.JournalEntry;
import com.ledger.journal.domain.JournalLine;

class CreateJournalEntryUseCaseTest {

    private FakeJournalEntryPersistencePort persistencePort;
    private CreateJournalEntryUseCase useCase;

    @BeforeEach
    void setUp() {
        persistencePort = new FakeJournalEntryPersistencePort();

        useCase = new CreateJournalEntryUseCase(
                persistencePort,
                new JournalEntryRequestHasher()
        );
    }

    @Test
    void shouldCreateAndSaveBalancedJournalEntry() {

        UUID tenantId = UUID.randomUUID();

        CreateJournalEntryCommand command =
                new CreateJournalEntryCommand(
                        tenantId,
                        LocalDate.of(2026, 12, 6),
                        "Office supplies purchase",
                        List.of(
                                new JournalLine(
                                        "EXPENSE",
                                        new BigDecimal("1000.00"),
                                        EntryDirection.DEBIT
                                ),
                                new JournalLine(
                                        "CASH",
                                        new BigDecimal("1000.00"),
                                        EntryDirection.CREDIT
                                )
                        )
                );

        JournalEntry result = useCase.execute(
                command,
                "test-idempotency-key"
        );

        assertNotNull(result);
        assertNotNull(result.id());
        assertEquals("Office supplies purchase", result.description());
        assertEquals(1, persistencePort.savedEntries.size());
        assertEquals(result, persistencePort.savedEntries.get(0));
        assertEquals(tenantId, persistencePort.lastTenantId);
        assertEquals(
                "test-idempotency-key",
                persistencePort.lastIdempotencyKey
        );
        assertNotNull(persistencePort.lastRequestHash);
        assertEquals(64, persistencePort.lastRequestHash.length());
    }

    @Test
    void shouldRejectUnbalancedEntryBeforeSaving() {

        UUID tenantId = UUID.randomUUID();

        CreateJournalEntryCommand command =
                new CreateJournalEntryCommand(
                        tenantId,
                        LocalDate.of(2026, 12, 6),
                        "Unbalanced transaction",
                        List.of(
                                new JournalLine(
                                        "EXPENSE",
                                        new BigDecimal("1000.00"),
                                        EntryDirection.DEBIT
                                ),
                                new JournalLine(
                                        "CASH",
                                        new BigDecimal("500.00"),
                                        EntryDirection.CREDIT
                                )
                        )
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> useCase.execute(command, "test-idempotency-key")
        );

        assertTrue(persistencePort.savedEntries.isEmpty());
    }

    private static class FakeJournalEntryPersistencePort
            implements JournalEntryPersistencePort {

        private final List<JournalEntry> savedEntries =
                new ArrayList<>();

        private UUID lastTenantId;
        private String lastIdempotencyKey;
        private String lastRequestHash;

        @Override
        public JournalEntry save(
                UUID tenantId,
                String idempotencyKey,
                String requestHash,
                JournalEntry journalEntry
        ) {
            this.lastTenantId = tenantId;
            this.lastIdempotencyKey = idempotencyKey;
            this.lastRequestHash = requestHash;

            savedEntries.add(journalEntry);

            return journalEntry;
        }
        @Override
public OffsetDateTime getPostedAt(UUID tenantId, UUID entryId) {
    return OffsetDateTime.now();
}
    }
}
