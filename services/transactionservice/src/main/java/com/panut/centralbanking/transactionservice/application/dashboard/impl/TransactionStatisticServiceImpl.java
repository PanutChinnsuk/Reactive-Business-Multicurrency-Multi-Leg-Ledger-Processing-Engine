package com.panut.centralbanking.transactionservice.application.dashboard.impl;

import com.panut.centralbanking.transactionservice.api.response.dashboard.DashboardResponseWrapper;
import com.panut.centralbanking.transactionservice.api.response.dashboard.data.AccumulatedTransactionData;
import com.panut.centralbanking.transactionservice.api.response.dashboard.section.DashboardStatisticResponse;
import com.panut.centralbanking.transactionservice.application.dashboard.query.SpecificationDateRange;
import com.panut.centralbanking.transactionservice.application.dashboard.query.TransactionDashboardQuery;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class TransactionStatisticServiceImpl {
    private final TransactionDashboardQuery query;

    public TransactionStatisticServiceImpl(TransactionDashboardQuery query) {
        this.query = query;
    }


    public Mono<AccumulatedTransactionData> countLastYear() {
        return query.countTransactionDuring(SpecificationDateRange.LAST_YEAR);
    }

    public Mono<AccumulatedTransactionData> countLastMonth() {
        return query.countTransactionDuring(SpecificationDateRange.LAST_MONTH);
    }

    public Mono<AccumulatedTransactionData> countLastDay() {
        return query.countTransactionDuring(SpecificationDateRange.LAST_DAY);
    }

    public Mono<DashboardStatisticResponse> countAll() {
        return Mono.zip(countLastYear(),
                countLastMonth(),
                countLastDay())
                .map(tuple -> {
                    var yearly = tuple.getT1();
                    var monthly = tuple.getT2();
                    var daily = tuple.getT3();

                    return new DashboardStatisticResponse(yearly, monthly, daily);
                });
    }
}
