package com.ledger.journal.application.port.out;

import com.ledger.journal.domain.JournalEntry;

import java.time.LocalDate;
import java.util.UUID;

public interface JournalEntryReversalPort {

    JournalEntry reverse(
            UUID tenantId,
            UUID originalEntryId,
            LocalDate reversalDate
    );
}