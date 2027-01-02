package com.panut.centralbanking.transactionservice.api.response.dashboard.data;

import io.netty.channel.local.LocalAddress;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
public class AccumulatedTransactionData {
    private LocalDateTime from;
    private LocalDateTime now;
    private Long transactionAmount;
}
