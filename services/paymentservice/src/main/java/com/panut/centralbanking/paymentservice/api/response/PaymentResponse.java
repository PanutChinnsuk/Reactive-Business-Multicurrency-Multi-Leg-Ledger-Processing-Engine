package com.panut.centralbanking.paymentservice.api.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.panut.centralbanking.paymentservice.api.request.PaymentRequest;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PaymentResponse {
    private String fromAccountNumber;
    private String toAccountNumber;
    private BigDecimal amount;
    private final LocalDateTime at = LocalDateTime.now();


    @JsonIgnore
    public static PaymentResponse fromRequest(final PaymentRequest r) {
        return new PaymentResponse(r.getMyAccountNumber(),
                r.getTargetAccountNumber(), r.getAmount());
    }
}
