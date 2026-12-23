package com.panut.centralbanking.transactionservice.infrastructure.repository;

import com.panut.centralbanking.transactionservice.infrastructure.model.audit.Audit;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface AuditRepository extends
        ReactiveCrudRepository<Audit, String> {
}
