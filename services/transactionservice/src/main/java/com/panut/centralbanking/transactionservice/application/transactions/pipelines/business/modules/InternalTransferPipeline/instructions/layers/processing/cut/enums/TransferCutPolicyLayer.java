package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.enums;

public enum TransferCutPolicyLayer {
    BEFORE_PROCESSING,
    AFTER_PROCESSING;

    public boolean BEFORE_PROCESSING() {
        return this == BEFORE_PROCESSING;
    }

    public boolean AFTER_PROCESSING() {
        return this == AFTER_PROCESSING;
    }
}
