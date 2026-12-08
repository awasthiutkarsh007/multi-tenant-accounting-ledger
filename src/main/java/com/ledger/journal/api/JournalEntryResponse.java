
package com.ledger.journal.api;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.ledger.journal.domain.JournalLine;

public record JournalEntryResponse(
        UUID id,
        OffsetDateTime postedAt,
        LocalDate entryDate,
        String description,
        List<JournalLine> lines,
        UUID reversalOfEntryId
) {
    public JournalEntryResponse {
        lines = List.copyOf(lines);
    }
}
