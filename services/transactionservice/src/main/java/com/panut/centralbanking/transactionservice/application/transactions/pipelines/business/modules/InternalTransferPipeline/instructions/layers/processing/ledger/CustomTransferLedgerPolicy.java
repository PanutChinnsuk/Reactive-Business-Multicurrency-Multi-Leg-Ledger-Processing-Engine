package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.ledger;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.ledger.enums.TransferLedgerPolicyEnum;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomTransferLedgerPolicy {
    @NotNull
    private TransferLedgerPolicyEnum policyEnum;

    @Nullable
    private String storedAccountIdentifier;

    @Nullable
    private String targetAccountIdentifier;

    @Nullable
    private String fromAccountIdentifier;



    private int order = 0;

    @JsonIgnore
    public CustomTransferLedgerPolicy(TransferLedgerPolicyEnum policyEnum) {
        this.policyEnum = policyEnum;
    }

    @JsonIgnore
    public CustomTransferLedgerPolicy withAccountId(final String  accountId) {
        this.storedAccountIdentifier = accountId;

        return this;
    }

    @JsonIgnore
    public CustomTransferLedgerPolicy continueTransaction(final String fromAccountKey,
                                                          final String targetAccountKey) {
        this.fromAccountIdentifier = fromAccountKey;
        this.targetAccountIdentifier = targetAccountKey;

        return this;
    }

    @JsonIgnore
    public CustomTransferLedgerPolicy order(final int order) {
        this.order = order;

        return this;
    }
}
