package com.ledger.journal.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record JournalLine(
        String accountCode,
        BigDecimal amount,
        EntryDirection direction
) {
    public JournalLine {
        Objects.requireNonNull(accountCode, "Account code is required");
        Objects.requireNonNull(amount, "Amount is required");
        Objects.requireNonNull(direction, "Direction is required");

        if (accountCode.isBlank()) {
            throw new IllegalArgumentException("Account code cannot be blank");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than 2 decimal places"
            );
        }
    }
}
