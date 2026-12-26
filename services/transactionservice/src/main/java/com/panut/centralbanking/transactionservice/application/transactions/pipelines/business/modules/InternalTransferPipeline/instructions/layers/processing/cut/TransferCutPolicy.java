package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.enums.TransferCutPolicyLayer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Objects;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TransferCutPolicy {
    private String targetAccountIdentifier;
    private String toAccountIdentifier;
    private BigDecimal percent;
    private TransferCutPolicyLayer transferCutPolicyLayer;
    private int order = 0;

    public TransferCutPolicy(String targetAccountIdentifier,
                             String toAccountIdentifier,
                             BigDecimal percent,
                             TransferCutPolicyLayer transferCutPolicyLayer) {
        this.targetAccountIdentifier = targetAccountIdentifier;
        this.toAccountIdentifier = toAccountIdentifier;
        this.percent = percent;
        this.transferCutPolicyLayer = transferCutPolicyLayer;
    }


    public BigDecimal getPercent() {
        Objects.requireNonNull(percent);

        var belowOrZero = percent.signum() <= 0;
        var exceeded = percent.compareTo(BigDecimal.ONE) > 0;

        if (belowOrZero || exceeded)
            throw new BusinessException("Invalid TransferCutPolicy percent format, current is "
            + percent + " but expected example: " + BigDecimal.valueOf(0.54));

        return percent;
    }

    @JsonIgnore
    public TransferCutPolicy order(final int order) {
        this.order = order;

        return this;
    }
}
