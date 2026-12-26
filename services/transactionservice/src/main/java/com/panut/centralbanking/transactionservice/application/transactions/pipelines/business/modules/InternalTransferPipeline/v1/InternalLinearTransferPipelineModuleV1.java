package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1;

import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.CurrencyPairData;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.query.ExpectedLedgerTypes;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.query.LedgerAccountQuery;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.InternalLinearTransferPipelineData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.enums.TransferCutPolicyLayer;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.results.PerAccountResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.chain.TransferMultiGetPipelineChain;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.repository.BusinessPipelineRepository;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.TransactionRegisterPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.FxRateData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.PreTransactionRegisterData;
import com.panut.centralbanking.transactionservice.core.FxDirection;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.*;

import static com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.policyhandler.InternalTransferPipelineProcessingLayerPolicyHandler.*;
import static com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.processors.InternalTransferPipelineProcessor.*;



@Component
@Slf4j
public class InternalLinearTransferPipelineModuleV1 {
    private final BusinessPipelineRepository repository;
    private final TransactionRegisterPipeline transactionRegisterPipeline;
    private final AccountServiceController accountServiceController;
    private final LedgerAccountQuery ledgerAccountQuery;
    private final FxRateServiceController fxRateServiceController;


    public InternalLinearTransferPipelineModuleV1(BusinessPipelineRepository repository,
                                                  TransactionRegisterPipeline transactionRegisterPipeline,
                                                  AccountServiceController accountServiceController,
                                                  LedgerAccountQuery ledgerAccountQuery,
                                                  FxRateServiceController fxRateServiceController) {
        this.repository = repository;
        this.transactionRegisterPipeline = transactionRegisterPipeline;
        this.accountServiceController = accountServiceController;
        this.ledgerAccountQuery = ledgerAccountQuery;
        this.fxRateServiceController = fxRateServiceController;
    }



    private final TransactionType FIXED_TRANSACTION_TYPE = TransactionType.INTERNAL;



    public Mono<TransactionCreationPipelineResult>
    defaultLinearCustomTransfer(final GetAccountsInfoForTransactionResponse accountsInfo,
                                final InternalLinearTransferPipelineData pipelineData) {
        return Mono.just(accountsInfo)
                .doOnNext(a ->
                        log.info("defaultLinearCustomTransfer started with accounts info for transaction " +
                                "response"))
                .flatMap(response -> ledgerAccountQuery
                        .getLedgerAccountMapByCodes(pipelineData.getLedgerCodes(),
                                ExpectedLedgerTypes.ALL())
                        .doOnNext(a -> log.info("Get ledger account map, " +
                                "allowed all type"))
                        .flatMap(ledgerCodeMap ->
                                new TransferMultiGetPipelineChain()
                                        .ledgerCodeMap(ledgerCodeMap))
                        .doOnNext(a -> log.info("Start a transfer (multiGet) data chain " +
                                "and put ledger account map into chain"))
                        .flatMap(chain ->
                                chain.accountsInfoForTransactionResponse(response))
                        .doOnNext(a -> log.info("put accounts info for transaction " +
                                "response into chain"))
                        .flatMap(chain -> {
                            boolean requiredFxRate = response.requiredFxRate() &&
                                    pipelineData.requiredFxRate();
                            log.info("CUSTOM TRANSACTION REQUIRED FX RATE? {}", requiredFxRate);
                            if (requiredFxRate) {
                                List<CurrencyPairData> currencyPairData = new ArrayList<>();

                                pipelineData.getCurrencyPairs().forEach(pair -> {

                                    var baseCurrency= accountsInfo
                                            .getAccount(pair.getBaseAccountId()).getAccountCurrency();
                                    var quoteQuote = accountsInfo
                                            .getAccount(pair.getQuoteAccountId()).getAccountCurrency();

                                    currencyPairData.add(new CurrencyPairData(baseCurrency, quoteQuote));

                                });


                                var multiGetRequest = new FxRateMultiGetLatestRequest(currencyPairData);

                                return fxRateServiceController.multiGetLatestFxRateExplicted(
                                                multiGetRequest)
                                        .doOnNext(a ->
                                                log.info("after get fx rate latest conversion"))
                                        .flatMap(latestConversions ->
                                                chain.fxRateMultiGetResponse(latestConversions))
                                        .doOnNext(a -> log.info("put fx rate " +
                                                "latest conversion into chain"));
                            }

                            return Mono.just(chain);
                        })

                )
                .flatMap(chain ->
                        chain.customAccountTransferDataMap(
                        pipelineData
                                .getCustomData()
                ))
                .map(chain -> {
                    var response = chain.getGetAccountsInfoForTransactionResponse();
                    var preProcessingAccountData =
                            chain.getCustomAccountTransferDataMap();

                    var transferPolicies = pipelineData.getLedgerPolicies();


                    Map<String, AccountData> postProcessingAccountData = new HashMap<>();
                    List<PerAccountResult> postProcessingAccountDataResults = new ArrayList<>();

                    if (pipelineData.requiredBeforeProcessingCutPolicies()) {
                        log.info("Applying account data and before processing cut policies");

                        var preProcessingPolicies = pipelineData
                                .getProcessingCutPolicies(TransferCutPolicyLayer.BEFORE_PROCESSING);
                        applyCutPolicies(preProcessingPolicies, accountsInfo,
                                preProcessingAccountData);
                    }



                    preProcessingAccountData.forEach((uniqueKey, data) -> {
                        var account = response.getAccount(data.getAccountId());
                        var perAccountResult = handlePerAccount(data, account,
                                chain);
                        var accountData = perAccountResult.getAccountData();
                        accountData.passContexts(data);

                        String key = getAccountDataIdentifierKey(accountData,
                                data.uniqueIdentityKey());


                        if (postProcessingAccountData.containsKey(key)) {
                            log.info("put accountData key unique");
                            postProcessingAccountData.put(accountData.getObjectIdentity(),
                                    accountData);
                        }else {
                            log.info("put accountData key {}", key);
                            postProcessingAccountData.put(key, accountData);
                        }





                        postProcessingAccountDataResults.add(perAccountResult);
                    });


                    if (pipelineData.requiredAfterProcessingCutPolicies()) {
                        log.info("Applying account data and after processing cut policies");

                        var postProcessingPolicies = pipelineData
                                .getProcessingCutPolicies(TransferCutPolicyLayer.AFTER_PROCESSING);
                        applyCutPolicies(postProcessingPolicies,
                                accountsInfo,
                                postProcessingAccountData);
                    }


                    if (transferPolicies != null) {
                        log.info("Applying account data and ledger policies");
                        applyLedgerPolicies(transferPolicies,
                                postProcessingAccountData,
                                postProcessingAccountDataResults,
                                chain);

                    }


                    var fxRateData = FxRateData.empty();

                    if (chain.hasFxDirection())
                        fxRateData = FxRateData.empty(FxDirection.MULTI);

                    log.info("final fxRateData direction, [}", fxRateData.getFxDirection());


                    return new PreTransactionRegisterData(FIXED_TRANSACTION_TYPE,
                            postProcessingAccountData.values()
                                    .stream()
                                    .toList(),
                            fxRateData)
                            .withTransactionMultiFxContext(chain, postProcessingAccountData);
                })
                .doOnNext(a -> log.info("pre register pipeline"))
                .flatMap(transactionRegisterPipeline::register);
    }



}
