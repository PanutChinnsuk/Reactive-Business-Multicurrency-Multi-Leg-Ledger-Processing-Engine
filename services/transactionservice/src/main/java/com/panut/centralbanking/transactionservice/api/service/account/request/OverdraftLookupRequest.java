package com.panut.centralbanking.transactionservice.api.service.account.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OverdraftLookupRequest {
    private String currentCustomerId;
    private String currentAccountId;
    private List<String> overdraftedIds;


}
