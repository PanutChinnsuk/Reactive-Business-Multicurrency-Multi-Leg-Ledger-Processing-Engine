package com.panut.centralbanking.transactionservice.application.transactions.transaction.service;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.application.idempotency.IdempotencyService;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.function.Function;

@Slf4j
@Component
public class TransactionServiceWrapper {
    private final IdempotencyService idempotencyService;

    public TransactionServiceWrapper(IdempotencyService idempotencyService) {
        this.idempotencyService = idempotencyService;
    }


    public <T,R> Mono<CommonResult<R>>
    answer(final Function<T, Mono<R>> transferFunction,
           final T body,
           final OperationSecurityRequest securityRequest,
           final Class<R> rClass) {
        return idempotencyService.checkIdempotencyWithWorker(securityRequest.getIdempotencyKey(),
                rClass)
                .doOnNext(notempty ->
                        log.info("found stored result with idempotency key, {}",
                                securityRequest.getIdempotencyKey()))
                .switchIfEmpty(transferFunction.apply(body)
                        .flatMap(result ->
                                idempotencyService.setIdempotency(securityRequest.getIdempotencyKey(),
                                        result))
                        .doOnNext(a ->
                                log.info("set idempotency result with transferwrapper with key, {}",
                                        securityRequest.getIdempotencyKey()))
                        .map(result ->
                                new CommonResult<>(result))
                );
    }
}
