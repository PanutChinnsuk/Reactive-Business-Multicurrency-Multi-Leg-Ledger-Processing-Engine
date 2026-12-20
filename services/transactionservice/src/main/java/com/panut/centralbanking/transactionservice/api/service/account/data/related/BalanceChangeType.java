package com.panut.centralbanking.transactionservice.api.service.account.data.related;

import java.util.List;

public enum BalanceChangeType {
    BALANCE,
    RESERVE,
    OVERDRAFTED;


    public boolean requiredTransactionOverdraftContent() {
        return this == OVERDRAFTED;
    }

    public boolean BALANCE() {
        return this == BALANCE;
    }

    public boolean RESERVE() {
        return this == RESERVE;
    }



    public static List<BalanceChangeType> getBalanceTypes() {
        return List.of(BALANCE, RESERVE);
    }

    public static List<BalanceChangeType> getOverdraftTypes() {
        return List.of(OVERDRAFTED);
    }
}
