package com.panut.centralbanking.transactionservice.application.audit;

import com.panut.centralbanking.appsecuritycore.usersecurity.UserSecurityContexts;
import com.panut.centralbanking.transactionservice.infrastructure.model.audit.Audit;
import com.panut.centralbanking.transactionservice.infrastructure.repository.AuditRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class AuditService {
    private final AuditRepository auditRepository;

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }


    public Audit auditObject(final String operation,
                       final String by) {
        return Audit.builder()
                .byUser(by)
                .operation(operation)
                .build();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Mono<Void> audit(final String operation) {
        return UserSecurityContexts.getPossibleCurrentUser()
                .flatMap(user -> {
                    String by = user.getUsername();

                    return auditRepository.save(auditObject(operation, by));
                })
                .doOnNext(a -> log.info("Successfully audited, by user: {}, operation: {}",
                        a.getByUser(), operation))
                .then()
                .onErrorResume(err -> {
                    log.error("Failed to audit, {}", err.getLocalizedMessage());

                    return Mono.empty();
                });

    }
}
