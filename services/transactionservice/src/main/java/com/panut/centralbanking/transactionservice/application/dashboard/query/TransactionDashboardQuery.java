package com.panut.centralbanking.transactionservice.application.dashboard.query;

import com.panut.centralbanking.transactionservice.api.response.dashboard.data.AccumulatedTransactionData;
import com.panut.centralbanking.transactionservice.infrastructure.repository.TransactionRepository;
import com.panut.centralbanking.transactionservice.infrastructure.specificationrepository.TransactionSpecificationRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
public class TransactionDashboardQuery {
    private final TransactionSpecificationRepository specificationRepository;

    public TransactionDashboardQuery(TransactionSpecificationRepository specificationRepository) {
        this.specificationRepository = specificationRepository;
    }


    public Mono<AccumulatedTransactionData> countTransactionDuring(final SpecificationDateRange dateRange) {
        return specificationRepository.countTransactionDuring(dateRange.getMinDate(),
                dateRange.getMaxDate())
                .map(count ->
                        new AccumulatedTransactionData(dateRange.getMinDate(),
                                dateRange.getMaxDate(), count));
    }
}
