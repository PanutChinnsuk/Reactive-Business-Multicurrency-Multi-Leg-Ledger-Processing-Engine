package com.panut.centralbanking.paymentservice.api.service.accountservice.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class AccountPaymentResponse {
    private Map<String,String> accountNumbersMap;
    private BigDecimal availableBalance;
}
