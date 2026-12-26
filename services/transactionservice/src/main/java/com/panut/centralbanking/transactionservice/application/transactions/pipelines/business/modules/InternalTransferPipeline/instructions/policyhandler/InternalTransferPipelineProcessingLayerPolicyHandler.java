package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.policyhandler;

import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.application.calculations.cuts.CutCalculator;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.abstracts.CuttableTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.TransferCutPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.ledger.CustomTransferLedgerPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.results.PerAccountResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.chain.TransferMultiGetPipelineChain;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.processors.InternalTransferPipelineProcessor.*;

@Slf4j
public class InternalTransferPipelineProcessingLayerPolicyHandler {


    public static <T extends CuttableTransferData> void applyCutPolicies(final List<TransferCutPolicy> cutPolicies,
                                                                   final GetAccountsInfoForTransactionResponse accountsInfo,
                                                                   Map<String, T> modifiableAccountData) {
        cutPolicies.forEach(policy -> {
            log.info("applying prcoessing cut policies, order {}",
                    policy.getOrder());

            var targetIdentifier = policy.getTargetAccountIdentifier();
            var toIdentifier = policy.getToAccountIdentifier();

            var targetData = modifiableAccountData.get(targetIdentifier);
            var toData = modifiableAccountData.get(toIdentifier);

            var percent = policy.getPercent();
            var toCurrency = accountsInfo.getAccount(toData.getAccountId())
                    .getAccountCurrency();

            BigDecimal fromAmount = targetData.getAmountToCut();
            BigDecimal cut = CutCalculator.cut(fromAmount, percent, toCurrency);


            log.info("cut converted from, {}", fromAmount);
            log.info("cut converted amount, {}", cut);

            if (targetData.getObjectIdentity().equals(toData.getObjectIdentity()))
                throw new SystemMisused("Does not allowed nested post processing cut" +
                        " using the same post processing data, considering initial" +
                        " a post processing data for nested post processing cut.");


            targetData.cut(cut);
            toData.acceptCut(cut);


            log.info("after cut original, {}", targetData.getAmountToCut());

            modifiableAccountData.put(targetIdentifier, (T) targetData);
            modifiableAccountData.put(toIdentifier, (T) toData);
        });
    }

    public static void applyLedgerPolicies(final List<CustomTransferLedgerPolicy> transferPolicies,
                                     Map<String, AccountData> modifiableAccountData,
                                     final List<PerAccountResult> perAccountResults,
                                     final TransferMultiGetPipelineChain chain) {
        transferPolicies.forEach(policy -> {
            var policyEnum = policy.getPolicyEnum();
            log.info("policy, {}, order, {}", policy, policy.getOrder());

            if (policyEnum.CONTINUE_TRANSACTION()) {
                log.info("is CONTINUE_TRANSACTION");
                var fromAccountKey = policy.getFromAccountIdentifier();
                var targetAccountKey = policy.getTargetAccountIdentifier();

                if (fromAccountKey == null && targetAccountKey == null)
                    throw new SystemMisused("Ledger policy has CONTINUE_TRANSACTION, " +
                            "required fromAccountKey and targetAccountKey, but fromAccountKey " +
                            "is " + fromAccountKey + ", and targetAccountKey is " + targetAccountKey);



                var fromData = modifiableAccountData.get(fromAccountKey);
                var targetData = modifiableAccountData.get(targetAccountKey);

                if (fromData == null)
                    throw new SystemMisused("Attempt to get from account with key: " + fromAccountKey +
                            " but keys are " + modifiableAccountData.keySet());
                if (targetData == null)
                    throw new SystemMisused("Attempt to get target account with key: " + targetAccountKey +
                            " but keys are " + modifiableAccountData.keySet());

                BigDecimal amountToPassOn = fromData.getConvertedAmount();



                var targetAccount = chain.getGetAccountsInfoForTransactionResponse()
                        .getAccount(targetData.getAccountId());
                var mergingWith = chain.getCustomAccountTransferDataMap()
                        .get(targetAccountKey).copy(amountToPassOn);
                var newResult = handlePerAccount(mergingWith,
                        targetAccount,
                        chain);

                log.info("POLICY APPLIED FOR {}, MERGING: {} with {}",targetAccountKey,
                        targetData.getConvertedAmount(),
                        newResult.getAccountData().getConvertedAmount());
                targetData.merge(newResult.getAccountData());

                log.info("POLICY APPLIED, MERGED RESULT: {}", targetData.getConvertedAmount());

                modifiableAccountData.put(targetAccountKey, targetData);
            }

            if (policyEnum.FILL_CLEARING_CREDIT_OR_DEBIT()) {
                log.info("is FILL_CLEARING_CREDIT_OR_DEBIT");
                AccountData modifying = getModifyingClearingAccountData(policy,
                        modifiableAccountData, policyEnum);
                log.info("convertedAmount before: {}",
                        modifying.getConvertedAmount());

                perAccountResults.forEach(result -> {
                    modifying.incrementAmount(
                            result.getAllAccumelated());
                });

                log.info("convertedAmount after: {}",
                        modifying.getConvertedAmount());

                modifiableAccountData.put(
                        getAccountDataIdentifierKey(modifying,
                                null),
                        modifying
                );

            }
        });
    }




}
