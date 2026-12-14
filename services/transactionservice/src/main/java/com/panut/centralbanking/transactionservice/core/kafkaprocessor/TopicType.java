package com.panut.centralbanking.transactionservice.core.kafkaprocessor;

public enum TopicType {
    SAME_CURRENCY_TRANSFER,
    SAME_CURRENCY_EXPENSE,
    SAME_CURRENCY_ASSET,
    FOREIGN_TO_FOREIGN,
    FOREIGN_TO_BASE,
    BASE_TO_FOREIGN,
    OVERDRAFT
}
