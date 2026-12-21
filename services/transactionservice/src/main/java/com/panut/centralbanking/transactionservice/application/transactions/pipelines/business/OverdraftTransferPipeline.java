package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business;

import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.OverdraftTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.OverdraftTransferPipeline.v1.OverdraftTransferPipelineModuleV1;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.repository.BusinessPipelineRepository;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@Slf4j
public class OverdraftTransferPipeline {
    private final AccountServiceController accountServiceController;
    private final OverdraftTransferPipelineModuleV1 v1Module;
    private final BusinessPipelineRepository repository;

    public OverdraftTransferPipeline(AccountServiceController accountServiceController,
                                     OverdraftTransferPipelineModuleV1 v1Module,
                                     BusinessPipelineRepository repository) {
        this.accountServiceController = accountServiceController;
        this.v1Module = v1Module;
        this.repository = repository;
    }

    private GetAccountsInfoForTransactionResponse defaultCompactPreset(
            final GetAccountsInfoForTransactionResponse any,
            final OverdraftTransferData data) {
        return any.sort()
                .expectedSize(data.getFixedSize())
                .expectedNonInternalSize(data.getFixedNonInternalSize())
                .expectedInternalSize(data.getFixedInternalSize())
                .expectedAllAccountStatusActive()
                .expectedBaseCurrencyInternalAccounts();
    }

    public Mono<TransactionCreationPipelineResult> transferOverdraft(
            final OverdraftTransferData data) {
        return repository.getAccountsInfoForTransaction(data)
                .map(info -> info.compact())
                .flatMap(info -> {
                    var targetCurrency = info.getAccount(data.getFromAccountId());

                    if (!targetCurrency.isBaseCurrency()) {
                        log.info("Account is not base currency, using foreign overdraft pipeline");
                        return transferOverdraftForeign(data, info);
                    }

                    log.info("Account is base currency, using non foreign overdraft pipeline");
                    return nonForeign(data, info);
                });
    }

    private Mono<TransactionCreationPipelineResult> transferOverdraftForeign(
            final OverdraftTransferData data,
            final GetAccountsInfoForTransactionResponse accountsInfo) {
        return Mono.just(accountsInfo)
                .map(info -> defaultCompactPreset(info,
                        data).expectedAllNonInternalNotBaseCurrency())
                .flatMap(info ->
                        v1Module.foreignHandling(data, info))
                .doOnSuccess(a ->
                        log.info("Successfully transfer overdrafted foreign"))
                .doOnError(err ->
                        log.info("Failed to transfer overdrafted foreign, {}",
                                err.getLocalizedMessage()));

    }


    private Mono<TransactionCreationPipelineResult> nonForeign(
            final OverdraftTransferData data,
            final GetAccountsInfoForTransactionResponse accountsInfo) {
        return Mono.just(accountsInfo)
                .map(info -> defaultCompactPreset(info,
                        data))
                .flatMap(info ->
                        v1Module.nonForeignHandling(data, info))
                .doOnSuccess(a ->
                        log.info("Successfully transfer overdrafted"))
                .doOnError(err ->
                        log.info("Failed to transfer overdrafted, {}",
                                err.getLocalizedMessage()));

    }


}
