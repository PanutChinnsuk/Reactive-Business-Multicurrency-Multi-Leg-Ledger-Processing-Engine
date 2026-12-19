package com.panut.centralbanking.accountservice.integration.isolation;

import com.panut.centralbanking.accountservice.core.AccountType;
import com.panut.centralbanking.accountservice.infrastructure.model.Account;
import com.panut.centralbanking.accountservice.infrastructure.model.AccountBalance;
import com.panut.centralbanking.accountservice.infrastructure.model.AccountProfile;
import com.panut.centralbanking.accountservice.infrastructure.repository.AccountProfileRepository;
import com.panut.centralbanking.accountservice.infrastructure.repository.AccountRepository;
import com.panut.centralbanking.accountservice.integration.testrepository.AccountBalanceTestRepository;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class AccountISO {
    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AccountBalanceTestRepository balanceTestRepository;

    @Autowired
    private AccountProfileRepository accountProfileRepository;

    private String customerId = SeededDatabase.ID_CUSTOMER_1;

    public Account account() {
        var acc = Account.builder()
                .customerId(customerId)
                .build();
        return accountRepository.save(acc).block();
    }

    public AccountProfile accountProfile(Account account) {
        var ap = AccountProfile.builder()
                .accountCurrency(CurrencyCode.THB)
                .accountNumber(UUID.randomUUID().toString())
                .accountType(AccountType.BANK)
                .accountId(account.getId())
                .build();

        return accountProfileRepository.save(ap).block();
    }


    public AccountBalance accountBalance(Account account,
                                         BigDecimal balance,
                                         BigDecimal overdrafted) {
       var accB = AccountBalance.builder()
               .accountId(account.getId())
               .balance(balance)
               .overdrafted(overdrafted)
               .build();

       return balanceTestRepository.save(accB).block();

    }

    public Account accountWithBalance(BigDecimal balance) {
        var acc = account();
        accountBalance(acc, balance, BigDecimal.ZERO);

        return acc;
    }

    public Account accountWithBalanceWithOverdrafted(BigDecimal balance,
                                                     BigDecimal overdrafted) {
        var acc = account();
        accountBalance(acc, balance, overdrafted);

        return acc;
    }
}
