package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcore.util.ListValues;
import com.panut.centralbanking.transactionservice.api.service.account.response.OverdraftLookupResponse;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.LedgerCode;
import lombok.Data;
import lombok.Getter;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.*;


@Getter
@Data
public class OverdraftTransferData implements AbstractPipelineTransferData{
    private final String fromAccountId;
    private String collectorAccountId;
    private final BigDecimal amount;
    private final int fixedNonInternalSize = 1;
    private final int fixedInternalSize = 1;
    private final int fixedSize = fixedNonInternalSize + fixedInternalSize;

    private LedgerCode ledgerCode;
    private Set<String> accountIdSet = new HashSet<>();


    private OverdraftLookupResponse overdraftLookupResponse;

    public OverdraftTransferData(String fromAccountId,
                                 BigDecimal amount) {
        this.fromAccountId = fromAccountId;
        this.amount = amount;
    }

    public OverdraftTransferData withCollectorAccountId(final String collectorAccountId) {
        this.collectorAccountId = collectorAccountId;

        return this;
    }

    public OverdraftTransferData withOverdraftLookupResponse(final OverdraftLookupResponse response) {
        this.overdraftLookupResponse = response;

        return this;
    }

    public OverdraftTransferData withLedgerCode(final LedgerCode ledgerCode) {
        this.ledgerCode = ledgerCode;
        return this;
    }






    @Override
    public Mono<Void> validate() {
        return Mono.defer(() -> {
            Objects.requireNonNull(fromAccountId, "fromAccountId");
            Objects.requireNonNull(collectorAccountId, "collectorAccountId");
            Objects.requireNonNull(ledgerCode, "ledgerCode");
            Objects.requireNonNull(overdraftLookupResponse, "lookupResponse");
            Objects.requireNonNull(overdraftLookupResponse.getTotalRequiredPay(),
                    "lookupResponse totalRequiredPay");
            return Mono.empty();
        });
    }

    @Override
    public Set<String> getLedgerCodeSet() {
        return Set.of(ledgerCode.getValue());
    }

    @Override
    public Set<String> asAccountIds() {
        this.accountIdSet.add(this.fromAccountId);
        this.accountIdSet.add(this.collectorAccountId);

        return this.accountIdSet;
    }


    public boolean hasOfOverdraftedIds() {
        return ListValues.hasValue(overdraftLookupResponse
                .getPossibleOfOverdraftedIds());
    }

    public boolean hasOfTransactionId() {
        return this.overdraftLookupResponse.getPossibleOfTransactionId() != null;
    }


    public boolean hasTransactionLinePinPoint() {
        return this.overdraftLookupResponse.getPossibleTransactionLineId() != null;
    }

    public String getPossibleOfTransactionId() {
        return this.overdraftLookupResponse.getPossibleOfTransactionId();
    }

    public String getPossibleTransactionLineId() {
        return this.overdraftLookupResponse.getPossibleTransactionLineId();
    }

    public List<String> getPossibleOfOverdraftedIds() {
        return this.overdraftLookupResponse.getPossibleOfOverdraftedIds();
    }

    public BigDecimal getTotalRequiredPay() {
        return this.overdraftLookupResponse.getTotalRequiredPay();
    }


}

