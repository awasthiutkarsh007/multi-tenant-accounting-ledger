
package com.ledger.payment.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.ledger.payment.api.PaymentWebhookRequest;
import com.ledger.payment.api.PaymentWebhookResponse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
class PaymentWebhookIdempotencyIntegrationTest {

    @Autowired
    private PaymentWebhookService paymentWebhookService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void shouldCreateOnlyOneEntryWhenSamePaymentWebhookIsDeliveredTwice() {

        UUID tenantId = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        String eventId = "webhook-test-" + UUID.randomUUID();

        PaymentWebhookRequest request = new PaymentWebhookRequest(
                eventId,
                tenantId,
                new BigDecimal("750.00"),
                "INR",
                OffsetDateTime.parse("2026-12-08T10:00:00+05:30")
        );

        String rawJson = """
                {"eventId":"%s","tenantId":"%s","amount":750.00,"currency":"INR","settledAt":"2026-12-08T10:00:00+05:30"}
                """.formatted(eventId, tenantId);

        byte[] rawBody = rawJson.getBytes(StandardCharsets.UTF_8);

        PaymentWebhookResponse firstResponse =
                paymentWebhookService.process(request, rawBody);

        PaymentWebhookResponse secondResponse =
                paymentWebhookService.process(request, rawBody);

        assertNotNull(firstResponse.journalEntryId());
        assertEquals(
                firstResponse.journalEntryId(),
                secondResponse.journalEntryId()
        );
        assertEquals("PROCESSED", secondResponse.status());
        assertEquals(true, secondResponse.duplicate());

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        Integer entryCount = transactionTemplate.execute(status -> {
            jdbcTemplate.queryForObject(
                    "SELECT set_config('app.current_tenant', ?, true)",
                    String.class,
                    tenantId.toString()
            );

            return jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM journal_entries WHERE id = ?",
                    Integer.class,
                    firstResponse.journalEntryId()
            );
        });

        assertEquals(1, entryCount);
    }
}
