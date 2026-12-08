
package com.ledger.journal.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.util.UUID;

import com.ledger.journal.domain.EntryDirection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "journal_lines")
public class JournalLineEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "journal_entry_id", nullable = false)
    private UUID journalEntryId;

    @Column(name = "line_number", nullable = false)
    private Integer lineNumber;

    @Column(name = "account_code", nullable = false, length = 100)
    private String accountCode;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 6)
    private EntryDirection direction;

    protected JournalLineEntity() {
    }

    public JournalLineEntity(
            UUID id,
            UUID tenantId,
            UUID journalEntryId,
            Integer lineNumber,
            String accountCode,
            BigDecimal amount,
            EntryDirection direction
    ) {
        this.id = id;
        this.tenantId = tenantId;
        this.journalEntryId = journalEntryId;
        this.lineNumber = lineNumber;
        this.accountCode = accountCode;
        this.amount = amount;
        this.direction = direction;
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public UUID getJournalEntryId() {
        return journalEntryId;
    }

    public Integer getLineNumber() {
        return lineNumber;
    }

    public String getAccountCode() {
        return accountCode;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public EntryDirection getDirection() {
        return direction;
    }
}
