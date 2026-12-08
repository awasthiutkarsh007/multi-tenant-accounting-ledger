
package com.ledger.account.application;

import com.ledger.account.application.port.out.AccountBalanceQueryPort;
import com.ledger.account.domain.AccountBalance;

import java.time.LocalDate;
import java.util.UUID;

public class GetAccountBalanceUseCase {

    private final AccountBalanceQueryPort balanceQueryPort;

    public GetAccountBalanceUseCase(
            AccountBalanceQueryPort balanceQueryPort
    ) {
        this.balanceQueryPort = balanceQueryPort;
    }

    public AccountBalance execute(
            UUID tenantId,
            String accountCode,
            LocalDate asOf
    ) {

        if (tenantId == null) {
            throw new IllegalArgumentException(
                    "Tenant ID is required"
            );
        }

        if (accountCode == null || accountCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Account code is required"
            );
        }

        if (asOf == null) {
            throw new IllegalArgumentException(
                    "As-of date is required"
            );
        }

        return balanceQueryPort.getBalance(
                tenantId,
                accountCode,
                asOf
        );
    }
}
