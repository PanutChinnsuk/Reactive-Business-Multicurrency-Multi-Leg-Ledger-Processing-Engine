package com.panut.centralbanking.paymentservice.application.payment;

import com.panut.centralbanking.paymentservice.infrastructure.eventmodel.PaymentEvent;
import com.panut.centralbanking.paymentservice.infrastructure.repository.PaymentEventRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class PaymentEventRepositoryManager {
    private final PaymentEventRepository paymentEventRepository;

    public PaymentEventRepositoryManager(PaymentEventRepository paymentEventRepository) {
        this.paymentEventRepository = paymentEventRepository;
    }


    public Mono<PaymentEvent> save(final PaymentEvent paymentEvent) {
        return this.paymentEventRepository.save(paymentEvent);
    }
}
