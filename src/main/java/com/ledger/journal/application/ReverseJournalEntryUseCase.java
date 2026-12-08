
package com.ledger.journal.application;

import com.ledger.journal.application.port.out.JournalEntryReversalPort;
import com.ledger.journal.domain.JournalEntry;

import java.time.LocalDate;
import java.util.UUID;

public class ReverseJournalEntryUseCase {

    private final JournalEntryReversalPort reversalPort;

    public ReverseJournalEntryUseCase(
            JournalEntryReversalPort reversalPort
    ) {
        this.reversalPort = reversalPort;
    }

    public JournalEntry execute(
            UUID tenantId,
            UUID originalEntryId,
            LocalDate reversalDate
    ) {

        if (tenantId == null) {
            throw new IllegalArgumentException(
                    "Tenant ID is required"
            );
        }

        if (originalEntryId == null) {
            throw new IllegalArgumentException(
                    "Journal entry ID is required"
            );
        }

        if (reversalDate == null) {
            throw new IllegalArgumentException(
                    "Reversal date is required"
            );
        }

        return reversalPort.reverse(
                tenantId,
                originalEntryId,
                reversalDate
        );
    }
}
