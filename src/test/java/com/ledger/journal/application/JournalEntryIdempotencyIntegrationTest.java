
package com.ledger.journal.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.ledger.journal.domain.EntryDirection;
import com.ledger.journal.domain.JournalEntry;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class JournalEntryIdempotencyIntegrationTest {

    @Autowired
    private CreateJournalEntryUseCase createJournalEntryUseCase;

    @Test
    void shouldCreateOnlyOneEntryWhenSameRequestIsSentTwice() {

        UUID tenantId = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        String idempotencyKey = "test-" + UUID.randomUUID();

        CreateJournalEntryCommand command =
                new CreateJournalEntryCommand(
                        tenantId,
                        LocalDate.of(2026, 12, 8),
                        "Idempotency integration test",
                        List.of(
                                new com.ledger.journal.domain.JournalLine(
                                        "TEST_EXPENSE",
                                        new BigDecimal("500.00"),
                                        EntryDirection.DEBIT
                                ),
                                new com.ledger.journal.domain.JournalLine(
                                        "TEST_CASH",
                                        new BigDecimal("500.00"),
                                        EntryDirection.CREDIT
                                )
                        )
                );

        JournalEntry firstResult =
                createJournalEntryUseCase.execute(command, idempotencyKey);

        JournalEntry secondResult =
                createJournalEntryUseCase.execute(command, idempotencyKey);

        assertNotNull(firstResult);
        assertNotNull(secondResult);

        // Both requests must return the same persisted journal entry.
        assertEquals(firstResult.id(), secondResult.id());
    }
}
