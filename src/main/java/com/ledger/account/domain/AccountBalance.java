
package com.ledger.account.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record AccountBalance(
        String accountCode,
        BigDecimal totalDebits,
        BigDecimal totalCredits,
        LocalDate asOf
) {

    public AccountBalance {
        Objects.requireNonNull(accountCode, "Account code is required");
        Objects.requireNonNull(totalDebits, "Total debits are required");
        Objects.requireNonNull(totalCredits, "Total credits are required");
        Objects.requireNonNull(asOf, "As-of date is required");

        if (accountCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Account code cannot be blank"
            );
        }
    }

    public BigDecimal getBalance() {
        return totalDebits.subtract(totalCredits);
    }
}
