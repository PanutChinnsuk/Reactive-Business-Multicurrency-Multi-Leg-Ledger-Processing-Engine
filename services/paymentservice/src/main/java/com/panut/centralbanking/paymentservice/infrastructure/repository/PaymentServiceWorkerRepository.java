package com.panut.centralbanking.paymentservice.infrastructure.repository;

import com.panut.centralbanking.paymentservice.core.WorkerName;
import com.panut.centralbanking.paymentservice.infrastructure.model.worker.PaymentServiceWorker;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface PaymentServiceWorkerRepository extends
        ReactiveCrudRepository<PaymentServiceWorker, String> {

    @Query("""
            SELECT w.* FROM payment_service_workers w
            WHERE w.worker_name = :workerName 
            FOR UPDATE
            """)
    Mono<PaymentServiceWorker> getWorker(@Param("workerName") WorkerName workerName);
}
