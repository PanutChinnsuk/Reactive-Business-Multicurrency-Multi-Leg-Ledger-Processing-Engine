package com.panut.centralbanking.paymentservice.integration;

import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.paymentservice.IntegrationDevTest;
import com.panut.centralbanking.paymentservice.application.clearing.module.PaymentEventClearingSchedulerModuleV1;
import com.panut.centralbanking.paymentservice.cleanup.RepositoryCleanup;
import com.panut.centralbanking.paymentservice.core.EventStatus;
import com.panut.centralbanking.paymentservice.infrastructure.eventmodel.PaymentEvent;
import com.panut.centralbanking.paymentservice.infrastructure.repository.PaymentEventRepository;
import com.panut.centralbanking.paymentservice.isolation.EventISO;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PaymentEventClearingModuleTest implements IntegrationDevTest {
    @MockitoSpyBean
    private PaymentEventClearingSchedulerModuleV1 v1Module;

    @Autowired
    private RepositoryCleanup cleanRepo;

    @MockitoSpyBean
    private PaymentEventRepository repository;

    @Autowired
    private EventISO iso;

    @MockitoSpyBean
    private KafkaTemplate<String, PaymentEvent> paymentTemplate;


    private PaymentEvent paymentEvent() {
        var event = iso.paymentEvent();

        doReturn(Flux.just(event))
                .when(repository)
                .findByStatus(any(EventStatus.class), anyInt());

        return event;
    }



    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanup();
    }

    @Test
    public void shouldSuccess() {
        var event = paymentEvent();

        doReturn(Mono.just(event.getId()))
                .when(v1Module)
                .sendKafka(any(PaymentEvent.class));

        StepVerifier.create(v1Module.clearPendings()
                        .then(repository.findById(event.getId()))
                        .map(a -> {
                            Assertions.assertEquals(EventStatus.COMPLETED,
                                    a.getEventStatus());

                            return a;
                        })


                )
                .expectNextCount(1)
                .verifyComplete();


        verify(repository)
                .completeByIds(anyCollection(),
                        any(EventStatus.class));

    }

    @Test
    public void shouldFailed() {
        var event = paymentEvent();

        doThrow(new IllegalStateException("a"))
                .when(paymentTemplate)
                .send(anyString(), any(PaymentEvent.class));

        StepVerifier.create(v1Module.clearPendings()
                        .then(repository.findById(event.getId()))
                        .map(a -> {
                            Assertions.assertEquals(EventStatus.PENDING,
                                    a.getEventStatus());

                            return a;
                        })


                )
                .expectNextCount(1)
                .verifyComplete();


        verify(repository, times(0))
                .completeByIds(anyCollection(),
                        any(EventStatus.class));

    }


}
