
package com.ledger.payment.infrastructure.persistence.repository;

import com.ledger.payment.infrastructure.persistence.entity.PaymentEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentEventJpaRepository
        extends JpaRepository<PaymentEventEntity, UUID> {

    Optional<PaymentEventEntity> findByTenantIdAndEventId(
            UUID tenantId,
            String eventId
    );
}
