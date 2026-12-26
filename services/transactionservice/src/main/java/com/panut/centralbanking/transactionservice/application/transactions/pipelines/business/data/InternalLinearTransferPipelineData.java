package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.information.InternalTransferCurrencyPair;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.entry.CustomTransferDataPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.TransferCutPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.enums.TransferCutPolicyLayer;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.ledger.CustomTransferLedgerPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1.data.CustomAccountTransferData;
import lombok.Getter;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

@Getter
public class InternalLinearTransferPipelineData implements AbstractPipelineTransferData {
    private final List<CustomAccountTransferData> customData;

    private final Set<CustomTransferDataPolicy> transferPolicies;
    private final List<CustomTransferLedgerPolicy> ledgerPolicies;
    private final List<InternalTransferCurrencyPair> currencyPairs;
    private final List<TransferCutPolicy> cutPolicies;




    private final int fixedMinimumSize = 2;
    private final int fixedSize;
    private final Set<String> accountIds;
    private final Set<String> ledgerCodes;




    public InternalLinearTransferPipelineData(List<CustomAccountTransferData> customData,
                                              Set<CustomTransferDataPolicy> transferPolicies,
                                              List<CustomTransferLedgerPolicy> ledgerPolicies,
                                              List<InternalTransferCurrencyPair> currencyPairs,
                                              List<TransferCutPolicy> cutPolicies) {


        this.customData = customData;
        this.transferPolicies = transferPolicies == null
            ? new HashSet<>()
            : transferPolicies;

        this.ledgerPolicies = ledgerPolicies == null
                ? new ArrayList<>()
                : ledgerPolicies
                .stream()
                .sorted(
                        Comparator.comparingInt(CustomTransferLedgerPolicy::getOrder)
                )
                .toList();
        this.currencyPairs = currencyPairs == null
                ? new ArrayList<>()
                : currencyPairs;

        this.cutPolicies =  cutPolicies == null
                ? new ArrayList<>()
                : cutPolicies
                .stream()
                .sorted(
                        Comparator.comparingInt(TransferCutPolicy::getOrder)
                )
                .toList();


        accountIds = customData
                .stream().map(CustomAccountTransferData::getAccountId)
                .collect(Collectors.toSet());

        ledgerCodes = customData
                .stream().map(data -> data.getLedgerCode().getValue())
                .collect(Collectors.toSet());


        this.fixedSize = accountIds.size();


    }


    @Override
    public Mono<Void> validate() {
        return Mono.defer(() -> {
            if (customData.size() < fixedMinimumSize)
                return Mono.error(
                        () -> new BusinessException("CustomAccountTransferData list size must have " +
                                "atleast size of " + fixedMinimumSize));

            return Mono.empty();
        });
    }



    @Override
    public Set<String> asAccountIds() {
        return accountIds;
    }

    @Override
    public Set<String> getLedgerCodeSet() {
        return ledgerCodes;
    }

    public boolean requiredFxRate() {
        return customData.stream()
                .anyMatch(data -> data.hasFxContext());
    }


    public boolean requiredAfterProcessingCutPolicies() {
        return cutPolicies.stream().anyMatch(policy ->
                policy.getTransferCutPolicyLayer().AFTER_PROCESSING());
    }

    public boolean requiredBeforeProcessingCutPolicies() {
        return cutPolicies.stream().anyMatch(policy ->
                policy.getTransferCutPolicyLayer().BEFORE_PROCESSING());
    }


    public List<TransferCutPolicy> getProcessingCutPolicies(
            final TransferCutPolicyLayer policyLayer
    ) {
        return cutPolicies
                .stream().filter(policy ->
                        policy.getTransferCutPolicyLayer().equals(policyLayer))
                .toList();
    }


}
