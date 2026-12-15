package com.panut.centralbanking.transactionservice.application.transactions.transaction.implement;

import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.BaseBuyForeignTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.ForeignBuyBaseTransferRequest;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.FxTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.BaseBuyForeignTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.ForeignBuyBaseTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.FxTransactionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Service
@Transactional(propagation = Propagation.REQUIRED)
public class FxTransactionServiceImpl implements FxTransactionService {
    private final FxTransferPipeline fxTransferPipeline;
    private final InternalAccountQueryServiceController internalAccountService;

    public FxTransactionServiceImpl(FxTransferPipeline fxTransferPipeline,
                                    InternalAccountQueryServiceController internalAccountService) {
        this.fxTransferPipeline = fxTransferPipeline;
        this.internalAccountService = internalAccountService;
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
    public Mono<TransactionCreationPipelineResult> foreignBuyBase(final AbsoluteTransferRequest r) {
        return internalAccountService.getFxInternalAccounts()
                .map(internalAccounts -> {
                    return foreignBuyBaseTransferData(r)
                            .withInternalFxProfitAccountId(internalAccounts.getFxProfitInternalAccountId())
                            .withInternalFxClearingAccountId(internalAccounts.getFxClearingInternalAccountId());
                })
                .flatMap(fxTransferPipeline::foreignBuyBase);
    }

    @Override
    public Mono<TransactionCreationPipelineResult> baseBuyForeign(final AbsoluteTransferRequest r) {
        return internalAccountService.getFxInternalAccounts()
                .map(internalAccounts -> {
                    return baseBuyForeignTransferData(r)
                            .withInternalCollectorAccountId(internalAccounts.getFxProfitInternalAccountId())
                            .withInternalClearingAccountId(internalAccounts.getFxClearingInternalAccountId());
                })
                .flatMap(fxTransferPipeline::baseBuyForeign);
    }
}
