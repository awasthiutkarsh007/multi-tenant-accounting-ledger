
package com.ledger.payment.application;

import com.ledger.journal.application.CreateJournalEntryCommand;
import com.ledger.journal.application.CreateJournalEntryUseCase;
import com.ledger.journal.domain.EntryDirection;
import com.ledger.journal.domain.JournalEntry;
import com.ledger.journal.domain.JournalLine;
import com.ledger.payment.api.PaymentWebhookRequest;
import com.ledger.payment.api.PaymentWebhookResponse;
import com.ledger.payment.domain.PaymentEventStatus;
import com.ledger.payment.infrastructure.persistence.entity.PaymentEventEntity;
import com.ledger.payment.infrastructure.persistence.repository.PaymentEventJpaRepository;
import com.ledger.payment.infrastructure.security.PaymentPayloadHasher;
import com.ledger.tenant.infrastructure.TenantSession;

import jakarta.persistence.EntityManager;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentWebhookService {

    private final PaymentEventJpaRepository eventRepository;
    private final CreateJournalEntryUseCase createJournalEntryUseCase;
    private final PaymentPayloadHasher payloadHasher;
    private final TenantSession tenantSession;
    private final EntityManager entityManager;
    private final TransactionTemplate transactionTemplate;

    public PaymentWebhookService(
            PaymentEventJpaRepository eventRepository,
            CreateJournalEntryUseCase createJournalEntryUseCase,
            PaymentPayloadHasher payloadHasher,
            TenantSession tenantSession,
            EntityManager entityManager,
            PlatformTransactionManager transactionManager
    ) {
        this.eventRepository = eventRepository;
        this.createJournalEntryUseCase = createJournalEntryUseCase;
        this.payloadHasher = payloadHasher;
        this.tenantSession = tenantSession;
        this.entityManager = entityManager;
        this.transactionTemplate =
                new TransactionTemplate(transactionManager);
    }

    public PaymentWebhookResponse process(
            PaymentWebhookRequest request,
            byte[] rawBody
    ) {
        validateRequest(request);

        String payloadHash = payloadHasher.hash(rawBody);

        PaymentEventEntity event = transactionTemplate.execute(status -> {
            tenantSession.setTenant(request.tenantId());

            String lockKey =
                    request.tenantId() + ":" + request.eventId();

            entityManager.createNativeQuery(
                    "SELECT pg_advisory_xact_lock(hashtextextended(:lockKey, 0))"
            )
            .setParameter("lockKey", lockKey)
            .getSingleResult();

            PaymentEventEntity existing = eventRepository
                    .findByTenantIdAndEventId(
                            request.tenantId(),
                            request.eventId()
                    )
                    .orElse(null);

            if (existing != null) {
                if (!existing.getPayloadHash().equals(payloadHash)) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Event ID already exists with a different payload"
                    );
                }

                return existing;
            }

            PaymentEventEntity newEvent = new PaymentEventEntity(
                    UUID.randomUUID(),
                    request.tenantId(),
                    request.eventId(),
                    payloadHash
            );

            return eventRepository.save(newEvent);
        });

        if (event == null) {
            throw new IllegalStateException(
                    "Unable to register payment event"
            );
        }

        if (event.getStatus() == PaymentEventStatus.PROCESSED) {
            return new PaymentWebhookResponse(
                    event.getEventId(),
                    event.getStatus().name(),
                    event.getJournalEntryId(),
                    true
            );
        }

        try {
            return transactionTemplate.execute(status -> {
                tenantSession.setTenant(request.tenantId());

                PaymentEventEntity currentEvent = eventRepository
                        .findByTenantIdAndEventId(
                                request.tenantId(),
                                request.eventId()
                        )
                        .orElseThrow(() -> new IllegalStateException(
                                "Payment event not found"
                        ));

                if (currentEvent.getStatus()
                        == PaymentEventStatus.PROCESSED) {
                    return new PaymentWebhookResponse(
                            currentEvent.getEventId(),
                            currentEvent.getStatus().name(),
                            currentEvent.getJournalEntryId(),
                            true
                    );
                }

                JournalEntry journalEntry =
                        createJournalEntryUseCase.execute(
                                new CreateJournalEntryCommand(
                                        request.tenantId(),
                                        request.settledAt().toLocalDate(),
                                        "Payment settlement: "
                                                + request.eventId()
                                                + " (" + request.currency() + ")",
                                        List.of(
                                                new JournalLine(
                                                        "BANK",
                                                        request.amount(),
                                                        EntryDirection.DEBIT
                                                ),
                                                new JournalLine(
                                                        "REVENUE",
                                                        request.amount(),
                                                        EntryDirection.CREDIT
                                                )
                                        )
                                ),
                                "payment:" + request.eventId()
                        );

                currentEvent.markProcessed(journalEntry.id());
                eventRepository.save(currentEvent);

                return new PaymentWebhookResponse(
                        currentEvent.getEventId(),
                        PaymentEventStatus.PROCESSED.name(),
                        journalEntry.id(),
                        false
                );
            });

        } catch (RuntimeException exception) {
            transactionTemplate.executeWithoutResult(status -> {
                tenantSession.setTenant(request.tenantId());

                eventRepository.findByTenantIdAndEventId(
                        request.tenantId(),
                        request.eventId()
                ).ifPresent(paymentEvent -> {
                    paymentEvent.markFailed(
                            exception.getMessage() == null
                                    ? "Payment processing failed"
                                    : exception.getMessage()
                    );
                    eventRepository.save(paymentEvent);
                });
            });

            throw exception;
        }
    }

    private void validateRequest(PaymentWebhookRequest request) {

        if (request == null
                || request.eventId() == null
                || request.eventId().isBlank()
                || request.eventId().length() > 255
                || request.tenantId() == null
                || request.amount() == null
                || request.amount().compareTo(BigDecimal.ZERO) <= 0
                || request.amount().scale() > 2
                || request.currency() == null
                || request.currency().isBlank()
                || request.settledAt() == null) {

            throw new IllegalArgumentException(
                    "Invalid payment webhook request"
            );
        }
    }
}
