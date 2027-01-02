package com.panut.centralbanking.transactionservice.api.response.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.panut.centralbanking.transactionservice.core.TransactionStatus;
import com.panut.centralbanking.transactionservice.infrastructure.model.Transaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransactionManagePipelineResult {
    private String transactionId;
    private TransactionStatus transactionStatus;


    @JsonIgnore
    public TransactionManagePipelineResult transaction(final Transaction transaction) {
        this.transactionId = transaction.getId();
        this.transactionStatus = transaction.getTransactionStatus();

        return this;
    }
}
