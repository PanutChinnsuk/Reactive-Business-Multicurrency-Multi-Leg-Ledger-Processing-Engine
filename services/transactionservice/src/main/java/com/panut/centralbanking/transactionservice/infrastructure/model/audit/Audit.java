package com.panut.centralbanking.transactionservice.infrastructure.model.audit;

import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.UUID;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("transaction_service_audits")
@NoArgsConstructor
@Getter
public class Audit extends UUIDBasedStringEntity {
    @Column("by_user")
    private String byUser;

    @Column("operation")
    private String operation;

    @Column("at")
    private LocalDateTime at;

    @Builder
    public Audit(String byUser,
                 String operation) {
        this.byUser = byUser;
        this.operation = operation;

        setInsert();
    }
}
