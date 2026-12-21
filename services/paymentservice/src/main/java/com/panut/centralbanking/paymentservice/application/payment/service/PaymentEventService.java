package com.panut.centralbanking.paymentservice.application.payment.service;

import com.panut.centralbanking.appcore.kafka.topics.KafkaWorker;
import com.panut.centralbanking.paymentservice.api.request.PaymentRequest;
import com.panut.centralbanking.paymentservice.application.payment.PaymentEventRepositoryManager;
import com.panut.centralbanking.paymentservice.core.TopicType;
import com.panut.centralbanking.paymentservice.infrastructure.eventmodel.PaymentEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Slf4j
@Service
public class PaymentEventService {
    private final PaymentEventRepositoryManager manager;

    public PaymentEventService(PaymentEventRepositoryManager manager) {
        this.manager = manager;
    }


    public Mono<PaymentEvent> issue(final String fromAcocuntId,
                                    final String toAccountId,
                                    final BigDecimal amount,
                                    final TopicType topicType) {
        return manager.save(
                PaymentEvent.builder()
                        .kafkaWorker(KafkaWorker.DEFAULT)
                        .principalAccountId(fromAcocuntId)
                        .targetAccountId(toAccountId)
                        .topicType(topicType)
                        .amount(amount)
                        .build()
        ).doOnNext(a -> log.info("issued payment outbox"));
    }
}
