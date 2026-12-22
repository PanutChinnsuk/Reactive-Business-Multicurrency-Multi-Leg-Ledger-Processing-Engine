package com.panut.centralbanking.paymentservice.application.clearing.module;

import com.panut.centralbanking.appcore.kafka.topics.SharedKafkaTopics;
import com.panut.centralbanking.paymentservice.application.property.EventClearingProperty;
import com.panut.centralbanking.paymentservice.application.worker.WorkerService;
import com.panut.centralbanking.paymentservice.core.EventStatus;
import com.panut.centralbanking.paymentservice.core.WorkerName;
import com.panut.centralbanking.paymentservice.infrastructure.eventmodel.PaymentEvent;
import com.panut.centralbanking.paymentservice.infrastructure.repository.PaymentEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class PaymentEventClearingSchedulerModuleV1 {
    private final PaymentEventRepository repository;
    private final KafkaTemplate<String, PaymentEvent> paymentTemplate;
    private final WorkerService workerService;
    private final EventClearingProperty property;

    public PaymentEventClearingSchedulerModuleV1(PaymentEventRepository repository,
                                                 KafkaTemplate<String, PaymentEvent> paymentTemplate,
                                                 WorkerService workerService,
                                                 EventClearingProperty property) {
        this.repository = repository;
        this.paymentTemplate = paymentTemplate;
        this.workerService = workerService;
        this.property = property;
    }

    private Mono<Void> update(final List<String> eventIds) {
        return repository.completeByIds(eventIds,
                EventStatus.COMPLETED)
                .doOnNext(a ->
                        log.info("Batch update by ids, size, {}", eventIds.size()));
    }

    public Mono<String> sendKafka(final PaymentEvent event) {
        return Mono.fromFuture(() -> {
            return paymentTemplate
                    .send(SharedKafkaTopics.PAYMENT_EVENTS +
                                    event.getKafkaWorker().name(),
                            event);
        }).thenReturn(event.getId()).onErrorResume(err -> {
                    log.info("Failed to publish event id, {}",
                            event.getId());
                    return Mono.<String>empty();
                });
    }

    public Mono<Void> clearPendings() {
        return workerService.initWorker(WorkerName.KAFKA)
                .thenMany(repository.findByStatus(EventStatus.PENDING,
                        property.getSizeLimit()))
                .flatMap(event -> {
                    return sendKafka(event);
                })
                .collectList()
                .flatMap(successIds -> {
                    if (successIds.isEmpty()) {
                        log.info("successIds is empty");
                        return Mono.empty();
                    }


                    return update(successIds);
                })
                .doOnSuccess(a -> log.info("Successfully cleared pending events."))
                .doOnError(err ->
                        log.info("Failed to clear pending events, {}",
                                err.getLocalizedMessage()));
    }


}
