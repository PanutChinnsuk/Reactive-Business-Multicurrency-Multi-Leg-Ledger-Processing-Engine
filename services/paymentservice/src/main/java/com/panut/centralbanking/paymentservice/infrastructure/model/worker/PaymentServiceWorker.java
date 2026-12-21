package com.panut.centralbanking.paymentservice.infrastructure.model.worker;


import com.panut.centralbanking.appR2dbccore.persistence.VersionedUUIDStringEntity;
import com.panut.centralbanking.paymentservice.core.WorkerName;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("payment_service_workers")
@NoArgsConstructor
@Getter
public class PaymentServiceWorker extends VersionedUUIDStringEntity {
    @Column("worker_name")
    private WorkerName workerName;

    @Column("last_worked")
    private LocalDateTime lastWorked;


    @Builder
    public PaymentServiceWorker(WorkerName workerName) {
        this.workerName = workerName;
    }

    public PaymentServiceWorker applyLastWorked() {
        this.lastWorked = LocalDateTime.now();

        return this;
    }

}
