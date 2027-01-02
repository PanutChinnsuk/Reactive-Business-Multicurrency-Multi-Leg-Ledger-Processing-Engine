package com.panut.centralbanking.transactionservice.api.response.dashboard.section;

import com.panut.centralbanking.transactionservice.api.response.dashboard.data.AccumulatedTransactionData;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class DashboardStatisticResponse {
    private AccumulatedTransactionData yearlyTransactionData;
    private AccumulatedTransactionData monthlyTransactionData;
    private AccumulatedTransactionData dailyTransactionData;
}
