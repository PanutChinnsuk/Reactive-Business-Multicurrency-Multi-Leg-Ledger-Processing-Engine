package com.panut.centralbanking.transactionservice.application.transactions.transaction.service;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.ForeignToForeignTransferRequest;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import reactor.core.publisher.Mono;

public interface FxToFxTransactionService {
    Mono<CommonResult<TransactionCreationPipelineResult>>
    foreignToForeign(AbsoluteTransferRequest r,
                     OperationSecurityRequest securityRequest);
}
