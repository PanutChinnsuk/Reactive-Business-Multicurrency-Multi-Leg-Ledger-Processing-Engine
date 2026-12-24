package com.panut.centralbanking.transactionservice.application.transactions.transaction.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.user.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.FxTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.BaseBuyForeignTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.ForeignBuyBaseTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.FxTransactionService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransactionServiceWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
@Transactional(propagation = Propagation.REQUIRED)
public class FxTransactionServiceImpl implements FxTransactionService {
    private final FxTransferPipeline fxTransferPipeline;
    private final InternalAccountQueryServiceController internalAccountService;
    private final TransactionServiceWrapper transactionServiceWrapper;

    public FxTransactionServiceImpl(FxTransferPipeline fxTransferPipeline,
                                    InternalAccountQueryServiceController internalAccountService,
                                    TransactionServiceWrapper transactionServiceWrapper) {
        this.fxTransferPipeline = fxTransferPipeline;
        this.internalAccountService = internalAccountService;
        this.transactionServiceWrapper = transactionServiceWrapper;
    }

    private ForeignBuyBaseTransferData foreignBuyBaseTransferData(final AbsoluteTransferRequest r) {
        return new ForeignBuyBaseTransferData(r.getPrincipalAccountId(),
                r.getTargetAccountId(),
                r.getAmount());
    }

    private BaseBuyForeignTransferData baseBuyForeignTransferData(final AbsoluteTransferRequest r) {
        return new BaseBuyForeignTransferData(r.getPrincipalAccountId(),
                r.getTargetAccountId(),
                r.getAmount());
    }

    @Override
    @AuditOperation("foreignBuyBase")
    public Mono<CommonResult<TransactionCreationPipelineResult>> foreignBuyBase(
            final AbsoluteTransferRequest r,
            final OperationSecurityRequest securityRequest) {
        return internalAccountService.getFxInternalAccounts()
                .map(internalAccounts -> {
                    return foreignBuyBaseTransferData(r)
                            .withInternalFxProfitAccountId(internalAccounts.getFxProfitInternalAccountId())
                            .withInternalFxClearingAccountId(internalAccounts.getFxClearingInternalAccountId());
                })
                .flatMap(request ->
                        transactionServiceWrapper.answer(
                                fxTransferPipeline::foreignBuyBase,
                                request,
                                securityRequest,
                                TransactionCreationPipelineResult.class
                        ));
    }

    @Override
    @AuditOperation("baseBuyForeign")
    public Mono<CommonResult<TransactionCreationPipelineResult>> baseBuyForeign(
            final AbsoluteTransferRequest r,
            final OperationSecurityRequest securityRequest) {
        return internalAccountService.getFxInternalAccounts()
                .map(internalAccounts -> {
                    return baseBuyForeignTransferData(r)
                            .withInternalCollectorAccountId(internalAccounts.getFxProfitInternalAccountId())
                            .withInternalClearingAccountId(internalAccounts.getFxClearingInternalAccountId());
                })
                .flatMap(request ->
                        transactionServiceWrapper.answer(
                                fxTransferPipeline::baseBuyForeign,
                                request,
                                securityRequest,
                                TransactionCreationPipelineResult.class
                        ));
    }
}
