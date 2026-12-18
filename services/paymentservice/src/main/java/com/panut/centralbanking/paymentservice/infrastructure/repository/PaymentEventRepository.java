package com.panut.centralbanking.paymentservice.infrastructure.repository;

import com.panut.centralbanking.paymentservice.infrastructure.eventmodel.PaymentEvent;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface PaymentEventRepository extends
        ReactiveCrudRepository<PaymentEvent, String> {
}
