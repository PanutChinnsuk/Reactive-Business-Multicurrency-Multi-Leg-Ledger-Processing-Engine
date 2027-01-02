package com.panut.centralbanking.securitygatewayservice.testrepository;


import com.panut.centralbanking.securitygatewayservice.infrastructure.model.RefreshSession;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface RefreshSessionTestRepository extends
        ReactiveCrudRepository<RefreshSession, String> {

    Mono<Void> deleteByUserId(String userId);
}
