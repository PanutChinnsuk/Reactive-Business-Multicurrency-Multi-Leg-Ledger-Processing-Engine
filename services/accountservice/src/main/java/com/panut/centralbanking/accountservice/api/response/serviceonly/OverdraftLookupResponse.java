package com.panut.centralbanking.accountservice.api.response.serviceonly;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OverdraftLookupResponse {
    private List<String> possibleOfOverdraftedIds;
    private String possibleOfTransactionId;
    private String possibleTransactionLineId;
    private BigDecimal totalRequiredPay = BigDecimal.ZERO;


    public OverdraftLookupResponse(List<String> possibleOfOverdraftedIds,
                                   String possibleOfTransactionId,
                                   String possibleTransactionLineId) {
        this.possibleOfOverdraftedIds = possibleOfOverdraftedIds;
        this.possibleOfTransactionId = possibleOfTransactionId;
        this.possibleTransactionLineId = possibleTransactionLineId;
    }


    public BigDecimal addTotalRequiredPay(final BigDecimal amount) {
        this.totalRequiredPay = this.totalRequiredPay
                .add(amount);

        return this.totalRequiredPay;
    }


}
