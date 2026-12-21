package com.panut.centralbanking.paymentservice.infrastructure.repository;

import com.panut.centralbanking.paymentservice.core.EventStatus;
import com.panut.centralbanking.paymentservice.infrastructure.eventmodel.PaymentEvent;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface PaymentEventRepository extends
        ReactiveCrudRepository<PaymentEvent, String> {


    @Query("""
            SELECT e.* FROM payment_events e
            WHERE e.status = :status LIMIT :sizeLimit
            """)
    Flux<PaymentEvent> findByStatus(@Param("status")EventStatus status,
                                    @Param("sizeLimit") int sizeLimit);



    @Modifying
    @Query("""
            UPDATE payment_events e 
            SET e.status = :status
            WHERE e.id IN (:eventIds)
            """)
    Mono<Void> completeByIds(@Param("eventIds")Collection<String> eventIds,
                             @Param("status") EventStatus toStatus);
}
