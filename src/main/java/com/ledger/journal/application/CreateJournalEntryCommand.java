
package com.ledger.journal.application;

import com.ledger.journal.domain.JournalLine;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record CreateJournalEntryCommand(
        UUID tenantId,
        LocalDate entryDate,
        String description,
        List<JournalLine> lines
) {
    public CreateJournalEntryCommand {
        Objects.requireNonNull(tenantId, "Tenant ID is required");
        Objects.requireNonNull(entryDate, "Entry date is required");
        Objects.requireNonNull(lines, "Journal lines are required");

        lines = List.copyOf(lines);
    }
}
