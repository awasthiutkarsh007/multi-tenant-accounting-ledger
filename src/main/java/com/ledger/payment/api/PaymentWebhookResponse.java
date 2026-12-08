
package com.ledger.payment.api;

import java.util.UUID;

public record PaymentWebhookResponse(
        String eventId,
        String status,
        UUID journalEntryId,
        boolean duplicate
) {
}
