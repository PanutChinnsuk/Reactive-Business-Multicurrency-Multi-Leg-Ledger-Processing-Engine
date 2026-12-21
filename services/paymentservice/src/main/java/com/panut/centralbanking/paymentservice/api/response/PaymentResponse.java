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
    private String identifier;
    private String fromAccountNumber;
    private String toAccountNumber;
    private BigDecimal amount;
    private final LocalDateTime at = LocalDateTime.now();


    @JsonIgnore
    public static PaymentResponse fromRequest(final PaymentRequest r) {
        return new PaymentResponse(null, r.getMyAccountNumber(),
                r.getTargetAccountNumber(), r.getAmount());
    }

    @JsonIgnore
    public PaymentResponse withIdentifier(final String identifier) {
        this.identifier = identifier;

        return this;
    }
}
