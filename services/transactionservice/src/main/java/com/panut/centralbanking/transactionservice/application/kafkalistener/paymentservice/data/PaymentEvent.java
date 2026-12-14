package com.panut.centralbanking.transactionservice.application.kafkalistener.paymentservice.data;

import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import com.panut.centralbanking.transactionservice.core.kafkaprocessor.KafkaWorker;
import com.panut.centralbanking.transactionservice.core.kafkaprocessor.TopicType;
import lombok.*;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEvent {
    private String id;
    private String principalAccountId;
    private String targetAccountId;
    private BigDecimal amount;
    private TopicType topicType;
    private KafkaWorker kafkaWorker;
    private LocalDateTime createdAt;



}
