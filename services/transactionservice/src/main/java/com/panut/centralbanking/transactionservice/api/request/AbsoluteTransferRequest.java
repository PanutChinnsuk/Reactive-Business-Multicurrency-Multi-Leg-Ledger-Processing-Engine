package com.panut.centralbanking.transactionservice.api.request;

import com.panut.centralbanking.transactionservice.application.kafkalistener.paymentservice.data.PaymentEvent;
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
public class AbsoluteTransferRequest {
    @NotBlank
    private String principalAccountId;

    @NotBlank
    private String targetAccountId;

    @NotNull
    @Positive
    private BigDecimal amount;

    public AbsoluteTransferRequest fromPaymentEvent(final PaymentEvent paymentEvent) {
        return new AbsoluteTransferRequest(paymentEvent.getPrincipalAccountId(),
                paymentEvent.getTargetAccountId(),
                paymentEvent.getAmount());
    }
}
