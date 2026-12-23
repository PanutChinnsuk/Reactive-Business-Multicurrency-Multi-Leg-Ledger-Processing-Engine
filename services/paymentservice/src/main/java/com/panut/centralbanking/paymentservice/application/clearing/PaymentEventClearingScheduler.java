package com.panut.centralbanking.paymentservice.application.clearing;

import com.panut.centralbanking.paymentservice.application.clearing.module.PaymentEventClearingSchedulerModuleV1;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Component
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class PaymentEventClearingScheduler {
    private final PaymentEventClearingSchedulerModuleV1 v1Module;

    public PaymentEventClearingScheduler(PaymentEventClearingSchedulerModuleV1 v1Module) {
        this.v1Module = v1Module;
    }


    @Scheduled(fixedDelayString = "#{(60000 * @eventClearingProperty.getScheduleMinutes)" +
            " + @eventClearingProperty.getScheduleMilliOffset}",
    initialDelay = 60000)
    public Mono<Void> clearPendings() {
        v1Module.clearPendings().subscribe();

        return Mono.empty();
    }
}
