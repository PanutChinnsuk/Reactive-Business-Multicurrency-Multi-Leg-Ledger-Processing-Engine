package com.panut.centralbanking.transactionservice.api.controller.action;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.appsecuritycore.operationsecurity.aspect.annotations.ValidateMatchedOperationKeyExpectsMono;
import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.InternalLinearTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.OverdraftTransferRequest;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import com.panut.centralbanking.transactionservice.application.idempotency.IdempotencyService;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/action/v1")
@PreAuthorize("hasAnyAuthority('ADMIN')")
public class TransferActionController {
    private final IdempotencyService idempotencyService;
    private final FxToFxTransactionService fxToFxTransactionService;
    private final FxTransactionService fxTransactionService;
    private final OverdraftTransactionService overdraftTransactionService;
    private final CommonTransactionService commonTransactionService;
    private final InternalLinearTransactionService internalLinearTransactionService;

    public TransferActionController(IdempotencyService idempotencyService,
                                       FxToFxTransactionService fxToFxTransactionService,
                                       FxTransactionService fxTransactionService,
                                       OverdraftTransactionService overdraftTransactionService,
                                       CommonTransactionService commonTransactionService,
                                    InternalLinearTransactionService internalLinearTransactionService) {
        this.idempotencyService = idempotencyService;
        this.fxToFxTransactionService = fxToFxTransactionService;
        this.fxTransactionService = fxTransactionService;
        this.overdraftTransactionService = overdraftTransactionService;
        this.commonTransactionService = commonTransactionService;
        this.internalLinearTransactionService = internalLinearTransactionService;
    }

    public ResponseEntity<CommonResult<TransactionCreationPipelineResult>>
    wrapResponseEntity(final CommonResult<TransactionCreationPipelineResult> any) {
        return new ResponseEntity<>(any, HttpStatus.OK);
    }


    @PostMapping("/same-currency")
    @ValidateMatchedOperationKeyExpectsMono(operationKey = "default")
    public Mono<ResponseEntity<CommonResult<TransactionCreationPipelineResult>>>
    sameCurrency(
           @RequestBody @Valid final OperationSecurityRequest securityRequest,
           @RequestBody @Valid final AbsoluteTransferRequest r) {
        return commonTransactionService.sameCurrencyTransfer(r, securityRequest)
                .map(this::wrapResponseEntity);
    }

    @PostMapping("/same-currency-asset")
    @ValidateMatchedOperationKeyExpectsMono(operationKey = "default")
    public Mono<ResponseEntity<CommonResult<TransactionCreationPipelineResult>>>
    sameCurrencyAsset(
            @RequestBody @Valid final OperationSecurityRequest securityRequest,
            @RequestBody @Valid final AbsoluteTransferRequest r) {
        return commonTransactionService.sameCurrencyAsset(r, securityRequest)
                .map(this::wrapResponseEntity);
    }

    @PostMapping("/same-currency-expense")
    @ValidateMatchedOperationKeyExpectsMono(operationKey = "default")
    public Mono<ResponseEntity<CommonResult<TransactionCreationPipelineResult>>>
    sameCurrencyExpense(
            @RequestBody @Valid final OperationSecurityRequest securityRequest,
            @RequestBody @Valid final AbsoluteTransferRequest r) {
        return commonTransactionService.sameCurrencyExpense(r, securityRequest)
                .map(this::wrapResponseEntity);
    }

    @PostMapping("/foreign-to-base")
    @ValidateMatchedOperationKeyExpectsMono(operationKey = "default")
    public Mono<ResponseEntity<CommonResult<TransactionCreationPipelineResult>>>
    foreignToBase(
            @RequestBody @Valid final OperationSecurityRequest securityRequest,
            @RequestBody @Valid final AbsoluteTransferRequest r) {
        return fxTransactionService.foreignBuyBase(r, securityRequest)
                .map(this::wrapResponseEntity);
    }

    @PostMapping("/base-to-foreign")
    @ValidateMatchedOperationKeyExpectsMono(operationKey = "default")
    public Mono<ResponseEntity<CommonResult<TransactionCreationPipelineResult>>>
    baseToForeign(
            @RequestBody @Valid final OperationSecurityRequest securityRequest,
            @RequestBody @Valid final AbsoluteTransferRequest r) {
        return fxTransactionService.baseBuyForeign(r, securityRequest)
                .map(this::wrapResponseEntity);
    }

    @PostMapping("/foreign-to-foreign")
    @ValidateMatchedOperationKeyExpectsMono(operationKey = "default")
    public Mono<ResponseEntity<CommonResult<TransactionCreationPipelineResult>>>
    foreignToForeign(
            @RequestBody @Valid final OperationSecurityRequest securityRequest,
            @RequestBody @Valid final AbsoluteTransferRequest r) {
        return fxToFxTransactionService.foreignToForeign(r, securityRequest)
                .map(this::wrapResponseEntity);
    }

    @PostMapping("/overdraft")
    @ValidateMatchedOperationKeyExpectsMono(operationKey = "default")
    public Mono<ResponseEntity<CommonResult<TransactionCreationPipelineResult>>>
    overdraf(
            @RequestBody @Valid final OperationSecurityRequest securityRequest,
            @RequestBody @Valid final OverdraftTransferRequest r) {
        return overdraftTransactionService.transferOverdraft(
                r, securityRequest
        ).map(this::wrapResponseEntity);
    }

    @PostMapping("/internal")
    @ValidateMatchedOperationKeyExpectsMono(operationKey = "default")
    public Mono<ResponseEntity<CommonResult<TransactionCreationPipelineResult>>>
    internal(
            @RequestBody @Valid final OperationSecurityRequest securityRequest,
            @RequestBody @Valid final InternalLinearTransferRequest r) {
        return internalLinearTransactionService
                .linear(r, securityRequest)
                .map(this::wrapResponseEntity);
    }
}
