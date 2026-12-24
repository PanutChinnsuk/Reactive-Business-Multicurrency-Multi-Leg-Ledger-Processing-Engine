package com.panut.centralbanking.transactionservice.application.transactions.transaction.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.user.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.FxToFxTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.FxToFxTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.FxToFxTransactionService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransactionServiceWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
@Transactional(propagation = Propagation.REQUIRED)
public class FxToFxTransactionServiceImpl implements FxToFxTransactionService {
    private final FxToFxTransferPipeline fxToFxTransferPipeline;
    private final InternalAccountQueryServiceController internalAccountService;
    private final TransactionServiceWrapper transactionServiceWrapper;

    public FxToFxTransactionServiceImpl(FxToFxTransferPipeline fxToFxTransferPipeline,
                                        InternalAccountQueryServiceController internalAccountService,
                                        TransactionServiceWrapper transactionServiceWrapper) {
        this.fxToFxTransferPipeline = fxToFxTransferPipeline;
        this.internalAccountService = internalAccountService;
        this.transactionServiceWrapper = transactionServiceWrapper;
    }


    private FxToFxTransferData fxToFxTransferData(final AbsoluteTransferRequest r) {
        return new FxToFxTransferData(r.getPrincipalAccountId(),
                r.getTargetAccountId(),
                r.getAmount());
    }

    @Override
    @AuditOperation("foreignToForeign")
    public Mono<CommonResult<TransactionCreationPipelineResult>> foreignToForeign(
            final AbsoluteTransferRequest r,
            final OperationSecurityRequest securityRequest) {
        return internalAccountService.getFxInternalAccounts()
                .map(internalAccounts -> {
                    return fxToFxTransferData(r)
                            .withCollectorAccountId(internalAccounts.getFxProfitInternalAccountId())
                            .withClearingAccountId(internalAccounts.getFxClearingInternalAccountId());
                })
                .flatMap(request ->
                        transactionServiceWrapper.answer(
                                fxToFxTransferPipeline::foreignToForeign,
                                request,
                                securityRequest,
                                TransactionCreationPipelineResult.class
                        ));
    }
}