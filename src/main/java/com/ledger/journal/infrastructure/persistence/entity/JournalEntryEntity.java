
package com.ledger.journal.infrastructure.persistence.entity;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "journal_entries")
public class JournalEntryEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "reversal_of_entry_id")
    private UUID reversalOfEntryId;

    @Column(
        name = "created_at",
        nullable = false,
        insertable = false,
        updatable = false
    )
    private OffsetDateTime createdAt;

    protected JournalEntryEntity() {
    }

    public JournalEntryEntity(
            UUID id,
            UUID tenantId,
            LocalDate entryDate,
            String description,
            UUID reversalOfEntryId
    ) {
        this.id = id;
        this.tenantId = tenantId;
        this.entryDate = entryDate;
        this.description = description;
        this.reversalOfEntryId = reversalOfEntryId;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public String getDescription() {
        return description;
    }

    public UUID getReversalOfEntryId() {
        return reversalOfEntryId;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
