
package com.ledger.payment.api;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record PaymentWebhookRequest(
        String eventId,
        UUID tenantId,
        BigDecimal amount,
        String currency,
        OffsetDateTime settledAt
) {
}
