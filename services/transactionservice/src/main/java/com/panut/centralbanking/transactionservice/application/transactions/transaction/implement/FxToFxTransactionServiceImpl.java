package com.panut.centralbanking.transactionservice.application.transactions.transaction.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.BaseBuyForeignTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.ForeignBuyBaseTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.ForeignToForeignTransferRequest;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.FxToFxTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.BaseBuyForeignTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.FxToFxTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.FxToFxTransactionService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransferServiceWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
@Transactional(propagation = Propagation.REQUIRED)
public class FxToFxTransactionServiceImpl implements FxToFxTransactionService {
    private final FxToFxTransferPipeline fxToFxTransferPipeline;
    private final InternalAccountQueryServiceController internalAccountService;
    private final TransferServiceWrapper transferServiceWrapper;

    public FxToFxTransactionServiceImpl(FxToFxTransferPipeline fxToFxTransferPipeline,
                                        InternalAccountQueryServiceController internalAccountService,
                                        TransferServiceWrapper transferServiceWrapper) {
        this.fxToFxTransferPipeline = fxToFxTransferPipeline;
        this.internalAccountService = internalAccountService;
        this.transferServiceWrapper = transferServiceWrapper;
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
                        transferServiceWrapper.answer(
                                fxToFxTransferPipeline::foreignToForeign,
                                request,
                                securityRequest
                        ));
    }
}