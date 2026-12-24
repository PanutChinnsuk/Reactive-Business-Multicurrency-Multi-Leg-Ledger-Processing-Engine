package com.panut.centralbanking.transactionservice.application.transactions.transaction.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.user.OverdraftTransferRequest;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.request.OverdraftLookupRequest;
import com.panut.centralbanking.transactionservice.api.service.internalaccount.InternalAccountQueryServiceController;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.OverdraftTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.OverdraftTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.OverdraftTransactionService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransactionServiceWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class OverdraftTransactionServiceImpl implements OverdraftTransactionService {
    private final OverdraftTransferPipeline overdraftTransferPipeline;
    private final InternalAccountQueryServiceController internalAccountService;
    private final TransactionServiceWrapper transactionServiceWrapper;
    private final AccountServiceController accountServiceController;

    public OverdraftTransactionServiceImpl(OverdraftTransferPipeline overdraftTransferPipeline,
                                           InternalAccountQueryServiceController internalAccountService,
                                           TransactionServiceWrapper transactionServiceWrapper,
                                           AccountServiceController accountServiceController) {
        this.overdraftTransferPipeline = overdraftTransferPipeline;
        this.internalAccountService = internalAccountService;
        this.transactionServiceWrapper = transactionServiceWrapper;
        this.accountServiceController = accountServiceController;
    }



    private Mono<OverdraftTransferData> lookupToData(
            final OverdraftTransferRequest r) {
        return Mono.defer(() -> {
            var request = new OverdraftLookupRequest(r.getCustomerId(),
                    r.getAccountId(),
                    r.getOverdraftedIds());


            return accountServiceController
                    .lookupOverdraft(request);
        }).map(response -> {
            var data = new OverdraftTransferData(r.getAccountId(), r.getAmount())
                    .withOverdraftLookupResponse(response);

            return data;
        });
    }

    @Override
    @AuditOperation("transferOverdraft")
    public Mono<CommonResult<TransactionCreationPipelineResult>> transferOverdraft(
            final OverdraftTransferRequest r,
            final OperationSecurityRequest securityRequest) {
        return internalAccountService.getFxInternalAccounts()
                .flatMap(internalAccounts -> {
                    return lookupToData(r)
                            .map(data ->
                                    data.withCollectorAccountId(internalAccounts
                                            .getFxProfitInternalAccountId()));
                })
                .flatMap(request ->
                        transactionServiceWrapper.answer(
                                overdraftTransferPipeline::transferOverdraft,
                                request,
                                securityRequest,
                                TransactionCreationPipelineResult.class
                        ));
    }
}
