
package com.ledger.journal.api;

import com.ledger.journal.domain.EntryDirection;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record JournalLineRequest(

        @NotBlank(message = "Account code is required")
        String accountCode,

        @NotNull(message = "Amount is required")
        @DecimalMin(
                value = "0.00",
                inclusive = false,
                message = "Amount must be greater than zero"
        )
        BigDecimal amount,

        @NotNull(message = "Direction is required")
        EntryDirection direction

) {
}
