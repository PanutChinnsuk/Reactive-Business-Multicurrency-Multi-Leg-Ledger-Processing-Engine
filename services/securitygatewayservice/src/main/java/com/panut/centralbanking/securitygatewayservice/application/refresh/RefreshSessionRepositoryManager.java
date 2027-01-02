package com.panut.centralbanking.securitygatewayservice.application.refresh;

import com.panut.centralbanking.securitygatewayservice.infrastructure.model.RefreshSession;
import com.panut.centralbanking.securitygatewayservice.infrastructure.repository.RefreshSessionRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class RefreshSessionRepositoryManager {
    private final RefreshSessionRepository repository;

    public RefreshSessionRepositoryManager(RefreshSessionRepository repository) {
        this.repository = repository;
    }



    public Mono<RefreshSession> save(final RefreshSession refreshSession) {
        return this.repository.save(refreshSession);
    }
}
