package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.results;

import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class PerAccountResult {
    private AccountData accountData;
    private BigDecimal accumelatedProfit = BigDecimal.ZERO;
    private BigDecimal accumelatedConverted = BigDecimal.ZERO;

    public PerAccountResult(AccountData accountData) {
        this.accountData = accountData;
    }


    public PerAccountResult accumelateProfit(final BigDecimal amount) {
        this.accumelatedProfit = this.accumelatedProfit.add(amount);

        return this;
    }

    public PerAccountResult accumelateConverted(final BigDecimal amount) {
        this.accumelatedConverted = this.accumelatedConverted.add(amount);

        return this;
    }

    public BigDecimal getAllAccumelated() {
        return this.accumelatedProfit.add(this.accumelatedConverted);
    }
}
