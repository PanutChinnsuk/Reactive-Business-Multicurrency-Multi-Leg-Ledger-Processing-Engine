package com.panut.centralbanking.paymentservice.infrastructure.repository;

import com.panut.centralbanking.paymentservice.infrastructure.eventmodel.PaymentEvent;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface PaymentRequestRepository extends
        ReactiveCrudRepository<PaymentEvent, String> {
}
