
package com.ledger.journal.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CreateJournalEntryRequest(

        @NotNull(message = "Entry date is required")
        LocalDate entryDate,

        @NotBlank(message = "Description is required")
        String description,

        @NotNull(message = "Journal lines are required")
        @Size(
                min = 2,
                message = "At least two journal lines are required"
        )
        List<@NotNull @Valid JournalLineRequest> lines

) {
}