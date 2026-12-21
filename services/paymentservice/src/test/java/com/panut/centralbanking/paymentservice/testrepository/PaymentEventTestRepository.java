package com.panut.centralbanking.paymentservice.testrepository;

import com.panut.centralbanking.paymentservice.infrastructure.eventmodel.PaymentEvent;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface PaymentEventTestRepository extends
        ReactiveCrudRepository<PaymentEvent, String> {
}
