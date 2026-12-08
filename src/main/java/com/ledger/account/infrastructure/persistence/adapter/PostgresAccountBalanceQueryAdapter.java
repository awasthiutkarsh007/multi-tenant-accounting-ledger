
package com.ledger.account.infrastructure.persistence.adapter;

import com.ledger.account.application.port.out.AccountBalanceQueryPort;
import com.ledger.account.domain.AccountBalance;
import com.ledger.journal.infrastructure.persistence.repository.JournalLineJpaRepository;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.ledger.tenant.infrastructure.TenantSession;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Repository
public class PostgresAccountBalanceQueryAdapter
        implements AccountBalanceQueryPort {

    private final JournalLineJpaRepository journalLineRepository;
    private final TenantSession tenantSession;

    public PostgresAccountBalanceQueryAdapter(
            JournalLineJpaRepository journalLineRepository,
             TenantSession tenantSession
    ) {
        this.journalLineRepository = journalLineRepository;
         this.tenantSession = tenantSession;
}
        

    @Override
    @Transactional(readOnly = true)
    public AccountBalance getBalance(
            UUID tenantId,
            String accountCode,
            LocalDate asOf
    ) {
        tenantSession.setTenant(tenantId);

        Object[] result =
                journalLineRepository.calculateAccountTotals(
                        tenantId,
                        accountCode,
                        asOf
                );

        Object[] totals = (Object[]) result[0];

        BigDecimal totalDebits =
                (BigDecimal) totals[0];

        BigDecimal totalCredits =
                (BigDecimal) totals[1];

        return new AccountBalance(
                accountCode,
                totalDebits,
                totalCredits,
                asOf
        );
    }
}
