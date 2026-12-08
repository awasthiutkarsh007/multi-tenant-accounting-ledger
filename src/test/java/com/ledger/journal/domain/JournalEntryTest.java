
package com.ledger.journal.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JournalEntryTest {

    @Test
    void shouldCreateBalancedJournalEntry() {

        JournalEntry entry = new JournalEntry(
                UUID.randomUUID(),
                LocalDate.now(),
                "Office expenses",
                List.of(
                        new JournalLine(
                                "CASH",
                                new BigDecimal("100.00"),
                                EntryDirection.CREDIT
                        ),
                        new JournalLine(
                                "EXPENSE",
                                new BigDecimal("100.00"),
                                EntryDirection.DEBIT
                        )
                ),
                null
        );

        assertNotNull(entry);
        assertEquals(2, entry.lines().size());
    }

    @Test
    void shouldRejectUnbalancedJournalEntry() {

        assertThrows(IllegalArgumentException.class, () ->
                new JournalEntry(
                        UUID.randomUUID(),
                        LocalDate.now(),
                        "Unbalanced transaction",
                        List.of(
                                new JournalLine(
                                        "CASH",
                                        new BigDecimal("100.00"),
                                        EntryDirection.DEBIT
                                ),
                                new JournalLine(
                                        "EXPENSE",
                                        new BigDecimal("90.00"),
                                        EntryDirection.CREDIT
                                )
                        ),
                        null
                )
        );
    }

    @Test
    void shouldRejectEntryWithLessThanTwoLines() {

        assertThrows(IllegalArgumentException.class, () ->
                new JournalEntry(
                        UUID.randomUUID(),
                        LocalDate.now(),
                        "Invalid transaction",
                        List.of(
                                new JournalLine(
                                        "CASH",
                                        new BigDecimal("100.00"),
                                        EntryDirection.DEBIT
                                )
                        ),
                        null
                )
        );
    }

    @Test
    void shouldReverseDebitAndCreditDirections() {

        JournalEntry original = new JournalEntry(
                UUID.randomUUID(),
                LocalDate.now(),
                "Original transaction",
                List.of(
                        new JournalLine(
                                "CASH",
                                new BigDecimal("100.00"),
                                EntryDirection.DEBIT
                        ),
                        new JournalLine(
                                "EXPENSE",
                                new BigDecimal("100.00"),
                                EntryDirection.CREDIT
                        )
                ),
                null
        );

        JournalEntry reversed = original.reverse(LocalDate.now());

        assertEquals(original.id(), reversed.reversalOfEntryId());

        assertEquals(
                EntryDirection.CREDIT,
                reversed.lines().get(0).direction()
        );

        assertEquals(
                EntryDirection.DEBIT,
                reversed.lines().get(1).direction()
        );

        assertEquals(
                new BigDecimal("100.00"),
                reversed.lines().get(0).amount()
        );

        // Original entry must remain unchanged.
        assertEquals(
                EntryDirection.DEBIT,
                original.lines().get(0).direction()
        );
    }

    @Test
    void shouldPreventModificationOfJournalLines() {

        List<JournalLine> lines = List.of(
                new JournalLine(
                        "CASH",
                        new BigDecimal("100.00"),
                        EntryDirection.DEBIT
                ),
                new JournalLine(
                        "EXPENSE",
                        new BigDecimal("100.00"),
                        EntryDirection.CREDIT
                )
        );

        JournalEntry entry = new JournalEntry(
                UUID.randomUUID(),
                LocalDate.now(),
                "Test transaction",
                lines,
                null
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> entry.lines().add(
                        new JournalLine(
                                "BANK",
                                new BigDecimal("50.00"),
                                EntryDirection.DEBIT
                        )
                )
        );
    }
}
