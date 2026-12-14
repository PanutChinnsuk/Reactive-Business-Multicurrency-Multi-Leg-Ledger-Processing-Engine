package com.panut.centralbanking.transactionservice.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OverdraftTransferRequest {
    @NotBlank
    private String accountId;

    @NotNull
    @Positive
    private BigDecimal amount;
}
