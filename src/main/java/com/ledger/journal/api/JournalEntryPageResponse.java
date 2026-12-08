
package com.ledger.journal.api;

import com.ledger.journal.domain.JournalEntry;

import java.util.List;

public record JournalEntryPageResponse(
        List<JournalEntryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public JournalEntryPageResponse {
        content = List.copyOf(content);
    }
}
