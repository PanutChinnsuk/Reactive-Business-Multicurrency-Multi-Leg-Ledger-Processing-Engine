package com.panut.centralbanking.accountservice.infrastructure.repository.queryresult;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class PaymentOwnershipQueryResult {
    private String id;
    private BigDecimal balance;
}
