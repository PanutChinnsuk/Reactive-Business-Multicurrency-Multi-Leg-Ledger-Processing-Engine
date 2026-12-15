package com.panut.centralbanking.accountservice.integration;

import com.panut.centralbanking.accountservice.IntegrationDevTest;
import com.panut.centralbanking.accountservice.application.accounts.accountprofile.service.AccountNumberGenerator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class AccountNumberGeneratorTest implements IntegrationDevTest {
    @Autowired
    private AccountNumberGenerator accountNumberGenerator;


    @Test
    public void shouldSimple() {
        Assertions.assertNotNull(accountNumberGenerator.simple(100000, 1000000));
    }
}
