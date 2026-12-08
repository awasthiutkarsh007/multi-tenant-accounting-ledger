package com.ledger.account.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountBalanceResponse(
        String accountCode,
        BigDecimal totalDebits,
        BigDecimal totalCredits,
        BigDecimal balance,
        LocalDate asOf
) {}