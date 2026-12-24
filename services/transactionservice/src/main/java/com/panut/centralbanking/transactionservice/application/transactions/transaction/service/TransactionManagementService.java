package com.panut.centralbanking.transactionservice.application.transactions.transaction.service;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.user.manage.TransactionIdRequest;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.TransactionManagePipelineResult;
import reactor.core.publisher.Mono;

public interface TransactionManagementService {
    Mono<CommonResult<TransactionManagePipelineResult>> authorize(
            TransactionIdRequest r,
            OperationSecurityRequest securityRequest);

    Mono<CommonResult<TransactionManagePipelineResult>> cancel(
            TransactionIdRequest r,
            OperationSecurityRequest securityRequest);

    Mono<CommonResult<TransactionCreationPipelineResult>> clone(
            TransactionIdRequest r,
            OperationSecurityRequest securityRequest);

    Mono<CommonResult<TransactionManagePipelineResult>> post(
            TransactionIdRequest r,
            OperationSecurityRequest securityRequest);

    Mono<CommonResult<TransactionManagePipelineResult>> reverse(
            TransactionIdRequest r,
            OperationSecurityRequest securityRequest);
}
