package com.panut.centralbanking.cardservice.application.cards.utils;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class CardInfoGenerator {
    private static final SecureRandom secureRandom = new SecureRandom();

    private static final long defaultCardNumberSectorMin = 1000L;
    private static final long defaultCardNumberSectorMax = 9999L;
    private static final long defaultCCVMin = 10000L;
    private static final long defaultCCVMax = 99999L;


    private String simple(long min, long max) {
        long random = secureRandom.nextLong(min, max);

        return String.valueOf(random) + "_";
    }

    private String simple() {
       return simple(defaultCardNumberSectorMin,
               defaultCardNumberSectorMax);
    }


    public String simplePreIndexCardNumber() {
        return new StringBuilder()
                .append(simple())
                .append(simple())
                .append(simple())
                .append(simple())
                .toString();
    }

    public String removePreIndex(
            final String preIndexCardNumber
    ) {
        return preIndexCardNumber.replace("_", "");
    }

    public String simplePreIndexCCV() {
        return simple(defaultCCVMin, defaultCCVMax);
    }
}
