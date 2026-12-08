
package com.ledger.journal.api;

import com.ledger.journal.application.CreateJournalEntryCommand;
import com.ledger.journal.application.CreateJournalEntryUseCase;
import com.ledger.journal.application.GetJournalEntryUseCase;
import com.ledger.journal.application.ReverseJournalEntryUseCase;
import com.ledger.journal.domain.JournalEntry;
import com.ledger.journal.domain.JournalLine;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;


import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/journal-entries")
public class JournalEntryController {

    private final CreateJournalEntryUseCase createJournalEntryUseCase;
    private final GetJournalEntryUseCase getJournalEntryUseCase;
    private final ReverseJournalEntryUseCase reverseJournalEntryUseCase;

  public JournalEntryController(
        CreateJournalEntryUseCase createJournalEntryUseCase,
        GetJournalEntryUseCase getJournalEntryUseCase,
        ReverseJournalEntryUseCase reverseJournalEntryUseCase
) {
    this.createJournalEntryUseCase = createJournalEntryUseCase;
    this.getJournalEntryUseCase = getJournalEntryUseCase;
    this.reverseJournalEntryUseCase = reverseJournalEntryUseCase;
}

    // 1. Create journal entry
    @PostMapping
    public ResponseEntity<JournalEntryResponse> createJournalEntry(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreateJournalEntryRequest request
    ) {

        List<JournalLine> lines = request.lines().stream()
                .map(line -> new JournalLine(
                        line.accountCode(),
                        line.amount(),
                        line.direction()
                ))
                .toList();

        CreateJournalEntryCommand command = new CreateJournalEntryCommand(
                tenantId,
                request.entryDate(),
                request.description(),
                lines
        );

        JournalEntry createdEntry = createJournalEntryUseCase.execute(
                command,
                idempotencyKey
        );

        OffsetDateTime postedAt = createJournalEntryUseCase.getPostedAt(
                tenantId,
                createdEntry.id()
        );

        JournalEntryResponse response = new JournalEntryResponse(
                createdEntry.id(),
                postedAt,
                createdEntry.entryDate(),
                createdEntry.description(),
                createdEntry.lines(),
                createdEntry.reversalOfEntryId()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. Retrieve journal entry by ID
    @GetMapping("/{id}")
    public ResponseEntity<JournalEntryResponse> getJournalEntry(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable("id") UUID entryId
    ) {

        JournalEntry journalEntry = getJournalEntryUseCase.execute(
                tenantId,
                entryId
        );

        OffsetDateTime postedAt = createJournalEntryUseCase.getPostedAt(
                tenantId,
                journalEntry.id()
        );

        JournalEntryResponse response = new JournalEntryResponse(
                journalEntry.id(),
                postedAt,
                journalEntry.entryDate(),
                journalEntry.description(),
                journalEntry.lines(),
                journalEntry.reversalOfEntryId()
        );

        return ResponseEntity.ok(response);
    }

    // 3. Retrieve paginated journal entries with optional date filters
    @GetMapping
    public ResponseEntity<JournalEntryPageResponse> getJournalEntries(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "entryDate"
                ).and(
                        Sort.by(
                                Sort.Direction.DESC,
                                "createdAt"
                        )
                )
        );

        Page<JournalEntry> journalEntries =
                getJournalEntryUseCase.execute(
                        tenantId,
                        from,
                        to,
                        pageable
                );

        List<JournalEntryResponse> content =
                journalEntries.getContent().stream()
                        .map(entry -> new JournalEntryResponse(
                                entry.id(),
                                createJournalEntryUseCase.getPostedAt(
                                        tenantId,
                                        entry.id()
                                ),
                                entry.entryDate(),
                                entry.description(),
                                entry.lines(),
                                entry.reversalOfEntryId()
                        ))
                        .toList();

        JournalEntryPageResponse response =
                new JournalEntryPageResponse(
                        content,
                        journalEntries.getNumber(),
                        journalEntries.getSize(),
                        journalEntries.getTotalElements(),
                        journalEntries.getTotalPages(),
                        journalEntries.isFirst(),
                        journalEntries.isLast()
                );

        return ResponseEntity.ok(response);
    }

    // 4. Reverse an existing journal entry
@PostMapping("/{id}/reverse")
public ResponseEntity<JournalEntryResponse> reverseJournalEntry(
        @RequestHeader("X-Tenant-Id") UUID tenantId,
        @PathVariable("id") UUID entryId
) {

    JournalEntry reversalEntry = reverseJournalEntryUseCase.execute(
            tenantId,
            entryId,
            LocalDate.now()
    );

    OffsetDateTime postedAt =
            createJournalEntryUseCase.getPostedAt(
                    tenantId,
                    reversalEntry.id()
            );

    JournalEntryResponse response = new JournalEntryResponse(
            reversalEntry.id(),
            postedAt,
            reversalEntry.entryDate(),
            reversalEntry.description(),
            reversalEntry.lines(),
            reversalEntry.reversalOfEntryId()
    );

    return ResponseEntity.status(HttpStatus.CREATED)
            .body(response);
}
}
