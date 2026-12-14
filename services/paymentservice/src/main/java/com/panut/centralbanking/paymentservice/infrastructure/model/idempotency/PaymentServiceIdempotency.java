package com.panut.centralbanking.paymentservice.infrastructure.model.idempotency;

import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table("payment_service_idempotency")
@NoArgsConstructor
@Getter
public class PaymentServiceIdempotency extends UUIDBasedStringEntity {
    @Column("content")
    private String content;


    @Builder
    public PaymentServiceIdempotency(String content) {
        this.content = content;

        setInsert();
    }
}
