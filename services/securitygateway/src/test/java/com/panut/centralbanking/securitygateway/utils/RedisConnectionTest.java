package com.panut.centralbanking.securitygateway.utils;

import com.panut.centralbanking.securitygateway.infrastructure.security.redis.service.RedisConnectionHealthService;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.doReturn;

public class RedisConnectionTest {

    public static void returnConnectionStatus(boolean isDuringFailure,
                                              RedisConnectionHealthService healthService) {
        doReturn(Mono.just(isDuringFailure))
                .when(healthService)
                .isDuringConnectionFailureStartMono();

        doReturn(isDuringFailure)
                .when(healthService)
                .isDuringConnectionFailure();
    }
}
