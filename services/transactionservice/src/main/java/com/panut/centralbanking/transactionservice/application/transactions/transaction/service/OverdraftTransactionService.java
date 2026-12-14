package com.panut.centralbanking.transactionservice.application.transactions.transaction.service;

import com.panut.centralbanking.transactionservice.api.request.OverdraftTransferRequest;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import reactor.core.publisher.Mono;

public interface OverdraftTransactionService {
    Mono<TransactionCreationPipelineResult> transferOverdraft(OverdraftTransferRequest r);
}
