package com.panut.centralbanking.transactionservice.api.request.user;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OverdraftTransferRequest {
    @NotBlank
    private String accountId;

    @NotBlank
    private String customerId;

    @NotNull
    @Positive
    private BigDecimal amount;

    @Nullable
    private List<String> overdraftedIds;

}
