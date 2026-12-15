package com.panut.centralbanking.accountservice.application.accounts.accountprofile.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Slf4j
@Component
public class AccountNumberGenerator {
    private final SecureRandom random = new SecureRandom();


    public String simple(final long min,
                         final long max) {
        var rand = random.nextLong(min, max);
        var rand2 = random.nextLong(min, max);
        var number = String.valueOf(rand) + String.valueOf(rand2);
        log.info("account number generator simple: {}", number);

        return number;
    }

    public String simple() {
        return simple(100_000, 1_000_000);
    }
}
