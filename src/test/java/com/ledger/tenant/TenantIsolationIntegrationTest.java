
package com.ledger.tenant;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.ledger.journal.application.CreateJournalEntryCommand;
import com.ledger.journal.application.CreateJournalEntryUseCase;
import com.ledger.journal.domain.EntryDirection;
import com.ledger.journal.domain.JournalEntry;
import com.ledger.journal.domain.JournalLine;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
class TenantIsolationIntegrationTest {

    @Autowired
    private CreateJournalEntryUseCase createJournalEntryUseCase;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void shouldPreventOneTenantFromReadingAnotherTenantsEntry() {

        UUID tenantA = UUID.fromString(
                "11111111-1111-1111-1111-111111111111"
        );

        UUID tenantB = UUID.fromString(
                "22222222-2222-2222-2222-222222222222"
        );

        CreateJournalEntryCommand command =
                new CreateJournalEntryCommand(
                        tenantA,
                        LocalDate.of(2026, 12, 8),
                        "Tenant isolation test",
                        List.of(
                                new JournalLine(
                                        "TEST_EXPENSE",
                                        new BigDecimal("100.00"),
                                        EntryDirection.DEBIT
                                ),
                                new JournalLine(
                                        "TEST_CASH",
                                        new BigDecimal("100.00"),
                                        EntryDirection.CREDIT
                                )
                        )
                );

        JournalEntry entry = createJournalEntryUseCase.execute(
                command,
                "tenant-test-" + UUID.randomUUID()
        );

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        Integer tenantBVisibleRows = transactionTemplate.execute(status -> {
            jdbcTemplate.queryForObject(
                    "SELECT set_config('app.current_tenant', ?, true)",
                    String.class,
                    tenantB.toString()
            );

            return jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM journal_entries WHERE id = ?",
                    Integer.class,
                    entry.id()
            );
        });

        assertEquals(0, tenantBVisibleRows);
    }
}
