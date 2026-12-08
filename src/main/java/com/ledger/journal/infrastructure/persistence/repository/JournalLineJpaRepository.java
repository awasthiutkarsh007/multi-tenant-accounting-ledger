
package com.ledger.journal.infrastructure.persistence.repository;

import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ledger.journal.infrastructure.persistence.entity.JournalLineEntity;

public interface JournalLineJpaRepository
        extends JpaRepository<JournalLineEntity, UUID> {

    List<JournalLineEntity> findByJournalEntryIdAndTenantIdOrderByLineNumberAsc(
            UUID journalEntryId,
            UUID tenantId
    );

    @Query("""
    SELECT
        COALESCE(SUM(
            CASE
                WHEN line.direction = 'DEBIT'
                THEN line.amount
                ELSE 0
            END
        ), 0),
        COALESCE(SUM(
            CASE
                WHEN line.direction = 'CREDIT'
                THEN line.amount
                ELSE 0
            END
        ), 0)
    FROM JournalLineEntity line
    JOIN JournalEntryEntity entry
        ON entry.id = line.journalEntryId
        AND entry.tenantId = line.tenantId
    WHERE line.tenantId = :tenantId
      AND line.accountCode = :accountCode
      AND entry.entryDate <= :asOf
    """)
Object[] calculateAccountTotals(
        @Param("tenantId") UUID tenantId,
        @Param("accountCode") String accountCode,
        @Param("asOf") LocalDate asOf
);
}
