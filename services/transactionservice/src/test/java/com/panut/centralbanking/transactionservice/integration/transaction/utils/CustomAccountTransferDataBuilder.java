package com.panut.centralbanking.transactionservice.integration.transaction.utils;

import com.panut.centralbanking.transactionservice.application.ledgeraccount.LedgerCode;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1.data.CustomAccountTransferData;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;

import java.math.BigDecimal;

public class CustomAccountTransferDataBuilder {

    public static CustomAccountTransferData customAccountTransferData(String accountId,
                                                                BigDecimal amount,
                                                                TransactionLineDirection direction,
                                                                String optionalUniqueIdentityKey) {
        return new CustomAccountTransferData(accountId,
                amount,
                null,
                LedgerCode.COMMON_TRANSFER,
                direction,
                optionalUniqueIdentityKey,
                null,
                null,
                null,
                null);
    }

    public static CustomAccountTransferData customAccountTransferData(String accountId,
                                                                BigDecimal amount,
                                                                TransactionLineDirection direction) {
        return customAccountTransferData(accountId, amount,
                direction, null);
    }

    public static CustomAccountTransferData customAccountTransferData(String accountId,
                                                                BigDecimal amount,
                                                                BigDecimal convertedAmount,
                                                                TransactionLineDirection direction,
                                                                String optionalUniqueIdentityKey) {
        return new CustomAccountTransferData(accountId,
                amount,
                convertedAmount,
                LedgerCode.COMMON_TRANSFER,
                direction,
                optionalUniqueIdentityKey,
                null,
                null,
                null,
                null);
    }

    public static CustomAccountTransferData customAccountTransferData(String accountId,
                                                                BigDecimal amount,
                                                                BigDecimal convertedAmount,
                                                                TransactionLineDirection direction) {
        return customAccountTransferData(accountId, amount, convertedAmount, direction,
                null);
    }


}
