
package com.ledger.config;

import com.ledger.journal.application.CreateJournalEntryUseCase;
import com.ledger.journal.application.GetJournalEntryUseCase;
import com.ledger.journal.application.JournalEntryRequestHasher;
import com.ledger.journal.application.port.out.JournalEntryPersistencePort;
import com.ledger.journal.application.port.out.JournalEntryQueryPort;

import com.ledger.account.application.GetAccountBalanceUseCase;
import com.ledger.account.application.port.out.AccountBalanceQueryPort;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ledger.journal.application.ReverseJournalEntryUseCase;
import com.ledger.journal.application.port.out.JournalEntryReversalPort;

@Configuration
public class JournalConfiguration {

    @Bean
    public JournalEntryRequestHasher journalEntryRequestHasher() {
        return new JournalEntryRequestHasher();
    }

    @Bean
    public CreateJournalEntryUseCase createJournalEntryUseCase(
            JournalEntryPersistencePort persistencePort,
            JournalEntryRequestHasher requestHasher
    ) {
        return new CreateJournalEntryUseCase(
                persistencePort,
                requestHasher
        );
    }

    @Bean
    public GetJournalEntryUseCase getJournalEntryUseCase(
            JournalEntryQueryPort queryPort
    ) {
        return new GetJournalEntryUseCase(queryPort);
    }

    @Bean
public ReverseJournalEntryUseCase reverseJournalEntryUseCase(
        JournalEntryReversalPort reversalPort
) {
    return new ReverseJournalEntryUseCase(reversalPort);
}

@Bean
public GetAccountBalanceUseCase getAccountBalanceUseCase(
        AccountBalanceQueryPort balanceQueryPort
) {
    return new GetAccountBalanceUseCase(balanceQueryPort);
}
}
