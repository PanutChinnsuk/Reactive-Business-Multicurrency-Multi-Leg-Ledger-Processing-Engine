package com.panut.centralbanking.transactionservice.application.transactions.transaction.service;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.SameCurrencyTransferRequest;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import reactor.core.publisher.Mono;


public interface CommonTransactionService {

    Mono<CommonResult<TransactionCreationPipelineResult>> sameCurrencyTransfer(AbsoluteTransferRequest r,
                                                                               OperationSecurityRequest securityRequest);
    Mono<CommonResult<TransactionCreationPipelineResult>> sameCurrencyExpense(AbsoluteTransferRequest r,
                                                                OperationSecurityRequest securityRequest);
    Mono<CommonResult<TransactionCreationPipelineResult>> sameCurrencyAsset(AbsoluteTransferRequest r,
                                                              OperationSecurityRequest securityRequest);


}
