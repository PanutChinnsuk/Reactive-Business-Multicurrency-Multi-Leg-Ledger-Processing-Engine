package com.panut.centralbanking.transactionservice.infrastructure.specificationrepository;

import com.panut.centralbanking.transactionservice.core.BalanceChangeEventStatus;
import com.panut.centralbanking.transactionservice.core.TransactionStatus;
import com.panut.centralbanking.transactionservice.infrastructure.model.Transaction;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface TransactionSpecificationRepository
        extends ReactiveCrudRepository<Transaction, String> {



    @Query("""
            SELECT COUNT(t.created_at) FROM transactions t
            WHERE t.created_at >= :minDate AND
            t.created_at <= :maxDate
            """)
    Mono<Long> countTransactionDuring(@Param("minDate")LocalDateTime minDate,
                                      @Param("maxDate") LocalDateTime maxDate);
}
