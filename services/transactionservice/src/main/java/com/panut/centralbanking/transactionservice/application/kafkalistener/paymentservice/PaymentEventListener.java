package com.panut.centralbanking.transactionservice.application.kafkalistener.paymentservice;


import com.panut.centralbanking.appcore.kafka.topics.SharedKafkaTopics;
import com.panut.centralbanking.transactionservice.application.idempotency.IdempotencyService;
import com.panut.centralbanking.transactionservice.application.kafkalistener.paymentservice.data.PaymentEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class PaymentEventListener {
    private final IdempotencyService idempotencyService;

    public PaymentEventListener(IdempotencyService idempotencyService) {
        this.idempotencyService = idempotencyService;
    }


    @RetryableTopic(
            dltStrategy = DltStrategy.FAIL_ON_ERROR
    )
    @KafkaListener(
            containerFactory = "paymentEventKafkaListener",
            topics = SharedKafkaTopics.PAYMENT_EVENTS
    )
    public void orchest(PaymentEvent paymentEvent) {

        var stream = idempotencyService
                .isProcessed(paymentEvent.getId())
                .flatMap(processed -> {
                    if (processed)
                        return Mono.just("Success");

                    //TO DO
                    return Mono.empty();
                }).then();

        stream.subscribe();
    }
}
