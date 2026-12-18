package com.panut.centralbanking.paymentservice.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PaymentRequest {
    @NotBlank
    private String myAccountNumber;

    @NotBlank
    private String targetAccountNumber;

    @NotNull
    @Positive
    private BigDecimal amount;
}
