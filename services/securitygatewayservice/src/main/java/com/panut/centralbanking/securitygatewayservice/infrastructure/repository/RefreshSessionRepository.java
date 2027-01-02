package com.panut.centralbanking.securitygatewayservice.infrastructure.repository;


import com.panut.centralbanking.securitygatewayservice.infrastructure.model.AccessSession;
import com.panut.centralbanking.securitygatewayservice.infrastructure.model.RefreshSession;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface RefreshSessionRepository extends
        ReactiveCrudRepository<RefreshSession, String> {
}
