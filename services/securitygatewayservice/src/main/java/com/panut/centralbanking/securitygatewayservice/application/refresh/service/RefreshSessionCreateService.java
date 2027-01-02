package com.panut.centralbanking.securitygatewayservice.application.refresh.service;

import com.panut.centralbanking.securitygatewayservice.application.refresh.RefreshSessionRepositoryManager;
import com.panut.centralbanking.securitygatewayservice.infrastructure.model.AccessSession;
import com.panut.centralbanking.securitygatewayservice.infrastructure.model.RefreshSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class RefreshSessionCreateService {
    private final RefreshSessionRepositoryManager manager;

    public RefreshSessionCreateService(RefreshSessionRepositoryManager manager) {
        this.manager = manager;
    }



    public Mono<RefreshSession> createRefreshSession(final AccessSession accessSession) {
        return manager.save(RefreshSession.builder()
                .session(accessSession)
                .build())
                .doOnNext(a -> log.info("Created refresh session."));
    }

}
