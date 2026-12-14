package com.panut.centralbanking.transactionservice.application.transactions.transaction.implement;

import com.panut.centralbanking.transactionservice.api.request.BaseBuyForeignTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.ForeignBuyBaseTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.ForeignToForeignTransferRequest;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.FxToFxTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.BaseBuyForeignTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.FxToFxTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.FxToFxTransactionService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class FxToFxTransactionServiceImpl implements FxToFxTransactionService {
    private final FxToFxTransferPipeline fxToFxTransferPipeline;
    private final InternalAccountQueryServiceController internalAccountService;

    public FxToFxTransactionServiceImpl(FxToFxTransferPipeline fxToFxTransferPipeline,
                                        InternalAccountQueryServiceController internalAccountService) {
        this.fxToFxTransferPipeline = fxToFxTransferPipeline;
        this.internalAccountService = internalAccountService;
    }


    private FxToFxTransferData fxToFxTransferData(final ForeignToForeignTransferRequest r) {
        return new FxToFxTransferData(r.getFromAccountId(),
                r.getToAccountId(),
                r.getBaseForeignAmount());
    }

    @Override
    public Mono<TransactionCreationPipelineResult> foreignToForeign(
            final ForeignToForeignTransferRequest r) {
        return internalAccountService.getFxInternalAccounts()
                .map(internalAccounts -> {
                    return fxToFxTransferData(r)
                            .withCollectorAccountId(internalAccounts.getFxProfitInternalAccountId())
                            .withClearingAccountId(internalAccounts.getFxClearingInternalAccountId());
                })
                .flatMap(fxToFxTransferPipeline::foreignToForeign);
    }
}