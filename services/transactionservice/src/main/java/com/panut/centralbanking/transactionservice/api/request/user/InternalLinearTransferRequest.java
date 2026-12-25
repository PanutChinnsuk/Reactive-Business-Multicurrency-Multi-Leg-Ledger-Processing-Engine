package com.panut.centralbanking.transactionservice.api.request.user;

import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.information.InternalTransferCurrencyPair;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.entry.CustomTransferDataPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.TransferCutPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.ledger.CustomTransferLedgerPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1.data.CustomAccountTransferData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Set;

@NotNull
@AllArgsConstructor
@Data
public class InternalLinearTransferRequest {
    @NotNull
    @NotEmpty
    private List<@Valid CustomAccountTransferData> customData;

    private Set<CustomTransferDataPolicy> transferPolicies;

    private List<@Valid CustomTransferLedgerPolicy> ledgerPolicies;

    private List<@Valid InternalTransferCurrencyPair> currencyPairs;

    private List<@Valid TransferCutPolicy> cutPolicies;
}
