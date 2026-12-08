package com.ledger.account.application.port.out;

import com.ledger.account.domain.AccountBalance;

import java.time.LocalDate;
import java.util.UUID;

public interface AccountBalanceQueryPort {

    AccountBalance getBalance(
            UUID tenantId,
            String accountCode,
            LocalDate asOf
    );
}