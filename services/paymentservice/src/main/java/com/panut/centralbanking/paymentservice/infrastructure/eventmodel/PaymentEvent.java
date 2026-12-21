package com.panut.centralbanking.paymentservice.infrastructure.eventmodel;

import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;

import com.panut.centralbanking.appcore.kafka.topics.KafkaWorker;
import com.panut.centralbanking.paymentservice.core.EventStatus;
import com.panut.centralbanking.paymentservice.core.TopicType;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table("payment_events")
@NoArgsConstructor
@Getter
public class PaymentEvent extends UUIDBasedStringEntity {
    @Column("principal_account_id")
    private String principalAccountId;

    @Column("target_account_id")
    private String targetAccountId;

    @Column("amount")
    private BigDecimal amount;

    @Column("topic_type")
    private TopicType topicType;

    @Column("kafka_worker")
    private KafkaWorker kafkaWorker;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("status")
    private EventStatus eventStatus;

    @Builder
    public PaymentEvent(String principalAccountId,
                        String targetAccountId,
                        BigDecimal amount,
                        TopicType topicType,
                        KafkaWorker kafkaWorker) {
        this.principalAccountId = principalAccountId;
        this.targetAccountId = targetAccountId;
        this.amount = amount;
        this.topicType = topicType;
        this.kafkaWorker = kafkaWorker == null
                ? KafkaWorker.DEFAULT
                : kafkaWorker;

        this.eventStatus = EventStatus.PENDING;

        setInsert();
    }
}
