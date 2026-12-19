package com.panut.centralbanking.transactionservice.api.service.account.response;

import com.panut.centralbanking.appcore.util.ListValues;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OverdraftLookupResponse {
    private List<String> possibleOfOverdraftedIds;
    private String possibleOfTransactionId;
    private String possibleTransactionLineId;
    private BigDecimal totalRequiredPay;









}
