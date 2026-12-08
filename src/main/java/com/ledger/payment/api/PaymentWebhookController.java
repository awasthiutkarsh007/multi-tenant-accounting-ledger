
package com.ledger.payment.api;


import java.io.IOException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ledger.payment.application.PaymentWebhookService;
import com.ledger.payment.infrastructure.security.PaymentSignatureVerifier;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/webhooks")
public class PaymentWebhookController {

    private final PaymentWebhookService paymentWebhookService;
    private final PaymentSignatureVerifier signatureVerifier;
    private final ObjectMapper objectMapper;

    public PaymentWebhookController(
            PaymentWebhookService paymentWebhookService,
            PaymentSignatureVerifier signatureVerifier,
            ObjectMapper objectMapper
    ) {
        this.paymentWebhookService = paymentWebhookService;
        this.signatureVerifier = signatureVerifier;
        this.objectMapper = objectMapper;
    }

    @PostMapping(
            value = "/payments",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<PaymentWebhookResponse> receivePayment(
            @RequestHeader("X-Signature") String signature,
            @RequestBody byte[] rawBody
    ) {

        if (!signatureVerifier.isValid(rawBody, signature)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid payment webhook signature"
            );
        }

        try {
            PaymentWebhookRequest request =
                    objectMapper.readValue(
                            rawBody,
                            PaymentWebhookRequest.class
                    );

            PaymentWebhookResponse response =
                    paymentWebhookService.process(request, rawBody);

            return ResponseEntity.ok(response);

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid payment webhook JSON"
            );
        }
    }
}