package com.panut.centralbanking.cardservice.application.cards.utils;

import java.security.SecureRandom;


public class CardInfoGenerator {
    private static final SecureRandom secureRandom = new SecureRandom();

    private static final long defaultCardNumberSectorMin = 1000L;
    private static final long defaultCardNumberSectorMax = 9999L;
    private static final long defaultCCVMin = 10000L;
    private static final long defaultCCVMax = 99999L;
    public static final int defaultCCVSize = 5;
    public static final int defaultCardNumberSize = 16;

    private static String simple(long min, long max) {
        long random = secureRandom.nextLong(min, max);

        return String.valueOf(random) + "_";
    }

    private static String simple() {
       return simple(defaultCardNumberSectorMin,
               defaultCardNumberSectorMax);
    }


    public static String simplePreIndexCardNumber() {
        return new StringBuilder()
                .append(simple())
                .append(simple())
                .append(simple())
                .append(simple())
                .toString();
    }

    public static String removePreIndex(
            final String preIndexCardNumber
    ) {
        return preIndexCardNumber.replace("_", "");
    }

    public static String simpleCCV() {
        return simple(defaultCCVMin, defaultCCVMax);
    }
}
