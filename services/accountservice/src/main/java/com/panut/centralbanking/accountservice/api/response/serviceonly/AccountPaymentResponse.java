package com.panut.centralbanking.accountservice.api.response.serviceonly;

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
