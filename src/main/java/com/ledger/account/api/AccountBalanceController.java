
package com.ledger.account.api;

import com.ledger.account.application.GetAccountBalanceUseCase;
import com.ledger.account.domain.AccountBalance;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountBalanceController {

    private final GetAccountBalanceUseCase getAccountBalanceUseCase;

    public AccountBalanceController(
            GetAccountBalanceUseCase getAccountBalanceUseCase
    ) {
        this.getAccountBalanceUseCase = getAccountBalanceUseCase;
    }

    @GetMapping("/{accountCode}/balance")
    public ResponseEntity<AccountBalanceResponse> getAccountBalance(
            @RequestHeader("X-Tenant-Id") UUID tenantId,
            @PathVariable String accountCode,
            @RequestParam LocalDate asOf
    ) {

        AccountBalance accountBalance =
                getAccountBalanceUseCase.execute(
                        tenantId,
                        accountCode,
                        asOf
                );

        BigDecimal balance = accountBalance.getBalance();

        AccountBalanceResponse response =
                new AccountBalanceResponse(
                        accountBalance.accountCode(),
                        accountBalance.totalDebits(),
                        accountBalance.totalCredits(),
                        balance,
                        accountBalance.asOf()
                );

        return ResponseEntity.ok(response);
    }
}
