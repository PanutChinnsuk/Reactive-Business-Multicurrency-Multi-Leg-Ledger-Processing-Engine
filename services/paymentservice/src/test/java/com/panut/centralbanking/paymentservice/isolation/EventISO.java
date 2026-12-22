package com.panut.centralbanking.paymentservice.isolation;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appcore.kafka.topics.KafkaWorker;
import com.panut.centralbanking.paymentservice.core.TopicType;
import com.panut.centralbanking.paymentservice.infrastructure.eventmodel.PaymentEvent;
import com.panut.centralbanking.paymentservice.infrastructure.repository.PaymentEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class EventISO {
    @Autowired
    private PaymentEventRepository paymentEventRepository;

    private String account1 = SeededDatabase.ID_NORMAL_ACCOUNT_1;
    private String account2 = SeededDatabase.ID_NORMAL_ACCOUNT_2;

    public PaymentEvent paymentEvent() {
        var e = PaymentEvent.builder()
                .topicType(TopicType.SAME_CURRENCY_TRANSFER)
                .amount(BigDecimal.TEN)
                .kafkaWorker(KafkaWorker.DEFAULT)
                .principalAccountId(account1)
                .targetAccountId(account2)
                .build();

        return paymentEventRepository.save(e).block();
    }
}
