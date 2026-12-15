package com.panut.centralbanking.transactionservice.core.kafkaprocessor;

public enum TopicType {
    SAME_CURRENCY_TRANSFER,
    SAME_CURRENCY_EXPENSE,
    SAME_CURRENCY_ASSET,
    FOREIGN_TO_FOREIGN,
    FOREIGN_TO_BASE,
    BASE_TO_FOREIGN,
    OVERDRAFT;


    public boolean SAME_CURRENCY_TRANSFER() {
        return this == SAME_CURRENCY_TRANSFER;
    }

    public boolean SAME_CURRENCY_EXPENSE() {
        return this == SAME_CURRENCY_EXPENSE;
    }

    public boolean SAME_CURRENCY_ASSET() {
        return this == SAME_CURRENCY_ASSET;
    }

    public boolean FOREIGN_TO_FOREIGN() {
        return this == FOREIGN_TO_FOREIGN;
    }

    public boolean FOREIGN_TO_BASE() {
        return this == FOREIGN_TO_BASE;
    }

    public boolean BASE_TO_FOREIGN() {
        return this == BASE_TO_FOREIGN;
    }

    public boolean OVERDRAFT() {
        return this == OVERDRAFT;
    }



}
