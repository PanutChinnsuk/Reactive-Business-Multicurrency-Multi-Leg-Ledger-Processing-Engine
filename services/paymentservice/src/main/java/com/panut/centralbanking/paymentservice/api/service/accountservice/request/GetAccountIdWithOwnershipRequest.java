package com.panut.centralbanking.paymentservice.api.service.accountservice.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class GetAccountIdWithOwnershipRequest {
    private String accountNumber;
    private String principalCustomerId;
}
