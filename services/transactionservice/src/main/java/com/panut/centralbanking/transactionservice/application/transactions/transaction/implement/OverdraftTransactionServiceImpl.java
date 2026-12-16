package com.panut.centralbanking.transactionservice.application.transactions.transaction.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.ForeignToForeignTransferRequest;
import com.panut.centralbanking.transactionservice.api.request.OverdraftTransferRequest;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.OverdraftTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.FxToFxTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.OverdraftTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.OverdraftTransactionService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransferServiceWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
@Transactional(propagation = Propagation.REQUIRED)
public class OverdraftTransactionServiceImpl implements OverdraftTransactionService {
    private final OverdraftTransferPipeline overdraftTransferPipeline;
    private final InternalAccountQueryServiceController internalAccountService;
    private final TransferServiceWrapper transferServiceWrapper;

    public OverdraftTransactionServiceImpl(OverdraftTransferPipeline overdraftTransferPipeline,
                                           InternalAccountQueryServiceController internalAccountService,
                                           TransferServiceWrapper transferServiceWrapper) {
        this.overdraftTransferPipeline = overdraftTransferPipeline;
        this.internalAccountService = internalAccountService;
        this.transferServiceWrapper = transferServiceWrapper;
    }

    private OverdraftTransferData overdraftTransferData(final AbsoluteTransferRequest r) {
        return new OverdraftTransferData(r.getPrincipalAccountId(),
                r.getAmount());
    }

    @Override
    public Mono<CommonResult<TransactionCreationPipelineResult>> transferOverdraft(
            final AbsoluteTransferRequest r,
            final OperationSecurityRequest securityRequest) {
        return internalAccountService.getFxInternalAccounts()
                .map(internalAccounts -> {
                    return overdraftTransferData(r)
                            .withCollectorAccountId(internalAccounts.getFxProfitInternalAccountId());
                })
                .flatMap(request ->
                        transferServiceWrapper.answer(
                                overdraftTransferPipeline::transferOverdraft,
                                request,
                                securityRequest
                        ));
    }
}
