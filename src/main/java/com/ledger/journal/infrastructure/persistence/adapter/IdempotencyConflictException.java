
package com.ledger.journal.infrastructure.persistence.adapter;

public class IdempotencyConflictException extends RuntimeException {

    public IdempotencyConflictException(String message) {
        super(message);
    }
}
