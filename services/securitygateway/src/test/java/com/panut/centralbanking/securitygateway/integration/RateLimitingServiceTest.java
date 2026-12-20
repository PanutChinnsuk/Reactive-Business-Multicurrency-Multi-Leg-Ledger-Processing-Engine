package com.panut.centralbanking.securitygateway.integration;

import com.panut.centralbanking.securitygateway.IntegrationDevTest;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.RateLimitingService;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.service.RedisConnectionHealthService;
import com.panut.centralbanking.securitygateway.utils.RedisConnectionTest;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.mockito.Mockito.*;

public class RateLimitingServiceTest implements IntegrationDevTest {
    @MockitoSpyBean
    private RateLimitingService rateLimitingService;

    @MockitoSpyBean
    private RedisConnectionHealthService healthService;




    @Test
    public void shouldFallbackOnConnectionFailure() {
        RedisConnectionTest.returnConnectionStatus(true, healthService);

        StepVerifier.create(rateLimitingService.rateLimit("s"))
                .thenAwait(Duration.ofSeconds(1))
                        .verifyComplete();


        verify(rateLimitingService)
                .fallback(anyString());
    }

    @Test
    public void shouldFallbackDueRedisFailure() {
        RedisConnectionTest.returnConnectionStatus(false, healthService);

        doThrow(new IllegalStateException("err"))
                .when(rateLimitingService).initAsyncProxyManager();

        StepVerifier.create(rateLimitingService.rateLimit("s"))
                .thenAwait(Duration.ofSeconds(1))
                .verifyComplete();


        verify(rateLimitingService)
                .fallback(anyString());
    }

}
