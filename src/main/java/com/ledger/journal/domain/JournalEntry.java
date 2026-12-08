
package com.ledger.journal.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record JournalEntry(
        UUID id,
        LocalDate entryDate,
        String description,
        List<JournalLine> lines,
        UUID reversalOfEntryId
) {

    public JournalEntry {
        Objects.requireNonNull(id, "Entry ID is required");
        Objects.requireNonNull(entryDate, "Entry date is required");
        Objects.requireNonNull(lines, "Journal lines are required");

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Description cannot be blank"
            );
        }

        // Defensive copy: prevent modification after creation.
        lines = List.copyOf(lines);

        if (lines.size() < 2) {
            throw new IllegalArgumentException(
                    "A journal entry must contain at least two lines"
            );
        }

        BigDecimal totalDebits = BigDecimal.ZERO;
        BigDecimal totalCredits = BigDecimal.ZERO;

        for (JournalLine line : lines) {
            if (line.direction() == EntryDirection.DEBIT) {
                totalDebits = totalDebits.add(line.amount());
            } else {
                totalCredits = totalCredits.add(line.amount());
            }
        }

        if (totalDebits.compareTo(totalCredits) != 0) {
            throw new IllegalArgumentException(
                    "Journal entry is unbalanced. Debits: "
                    + totalDebits + ", Credits: " + totalCredits
            );
        }
    }

    public JournalEntry reverse(LocalDate reversalDate) {

        List<JournalLine> reversedLines = lines.stream()
                .map(line -> new JournalLine(
                        line.accountCode(),
                        line.amount(),
                        line.direction() == EntryDirection.DEBIT
                                ? EntryDirection.CREDIT
                                : EntryDirection.DEBIT
                ))
                .toList();

        return new JournalEntry(
                UUID.randomUUID(),
                reversalDate,
                "Reversal of entry: " + id,
                reversedLines,
                id
        );
    }
}
