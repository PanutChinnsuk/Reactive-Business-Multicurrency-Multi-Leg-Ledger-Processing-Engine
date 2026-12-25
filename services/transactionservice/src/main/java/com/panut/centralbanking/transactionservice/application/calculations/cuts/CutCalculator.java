package com.panut.centralbanking.transactionservice.application.calculations.cuts;

import com.panut.centralbanking.appcurrencycore.CurrencyCode;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CutCalculator {


    public static BigDecimal cut(final BigDecimal from,
                                 final BigDecimal percent,
                                 final CurrencyCode targetCurrency) {
        var cutAmount = from.multiply(percent)
                .setScale(targetCurrency.getCurrencyDigits(),
                        RoundingMode.HALF_EVEN);


        return cutAmount;
    }
}
