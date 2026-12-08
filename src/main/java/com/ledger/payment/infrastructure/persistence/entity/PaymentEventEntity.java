
package com.ledger.payment.infrastructure.persistence.entity;

import com.ledger.payment.domain.PaymentEventStatus;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "payment_events",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_tenant_payment_event",
                        columnNames = {"tenant_id", "event_id"}
                )
        }
)
public class PaymentEventEntity {

    @Id
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "event_id", nullable = false)
    private String eventId;

    @Column(name = "payload_hash", nullable = false, length = 64)
    private String payloadHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentEventStatus status;

    @Column(name = "journal_entry_id")
    private UUID journalEntryId;

    @Column(name = "received_at", nullable = false)
    private OffsetDateTime receivedAt;

    @Column(name = "processed_at")
    private OffsetDateTime processedAt;

    @Column(name = "last_error")
    private String lastError;

    protected PaymentEventEntity() {
    }

    public PaymentEventEntity(
            UUID id,
            UUID tenantId,
            String eventId,
            String payloadHash
    ) {
        this.id = id;
        this.tenantId = tenantId;
        this.eventId = eventId;
        this.payloadHash = payloadHash;
        this.status = PaymentEventStatus.RECEIVED;
        this.receivedAt = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getTenantId() {
        return tenantId;
    }

    public String getEventId() {
        return eventId;
    }

    public String getPayloadHash() {
        return payloadHash;
    }

    public PaymentEventStatus getStatus() {
        return status;
    }

    public UUID getJournalEntryId() {
        return journalEntryId;
    }

    public OffsetDateTime getReceivedAt() {
        return receivedAt;
    }

    public OffsetDateTime getProcessedAt() {
        return processedAt;
    }

    public String getLastError() {
        return lastError;
    }

    public void markProcessed(UUID journalEntryId) {
        this.status = PaymentEventStatus.PROCESSED;
        this.journalEntryId = journalEntryId;
        this.processedAt = OffsetDateTime.now();
        this.lastError = null;
    }

    public void markFailed(String error) {
        this.status = PaymentEventStatus.FAILED;
        this.lastError = error;
    }
}
