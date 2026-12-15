package com.panut.centralbanking.accountservice.application.accounts.accountprofile.service;

import com.panut.centralbanking.accountservice.api.data.AccountProfileCreateData;
import com.panut.centralbanking.accountservice.application.accounts.accountprofile.AccountProfileRepositoryManager;
import com.panut.centralbanking.accountservice.infrastructure.model.AccountProfile;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class AccountProfileCreateService {
    private final AccountProfileRepositoryManager manager;
    private final AccountNumberGenerator accountNumberGenerator;

    public AccountProfileCreateService(AccountProfileRepositoryManager manager,
                                       AccountNumberGenerator accountNumberGenerator) {
        this.manager = manager;
        this.accountNumberGenerator = accountNumberGenerator;
    }


    public Mono<AccountProfile> createAccountProfile(final String accountId,
                                                     final AccountProfileCreateData data) {
        return manager.save(AccountProfile.builder()
                .accountId(accountId)
                .accountType(data.getAccountType())
                .accountCurrency(data.getCurrencyCode())
                .accountNumber(accountNumberGenerator.simple())
                .build())
                .doOnSuccess(a -> log.info("Created account profile."))
                .doOnError(error -> log.error("Failed to create account " +
                        "profile {}", error.getLocalizedMessage()));
    }

}
