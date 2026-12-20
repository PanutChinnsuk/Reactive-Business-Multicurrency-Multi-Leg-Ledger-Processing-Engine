package com.panut.centralbanking.securitygateway.integration;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appsecuritycore.usersecurity.context.UserPrincipal;
import com.panut.centralbanking.securitygateway.IntegrationDevTest;
import com.panut.centralbanking.securitygateway.infrastructure.modelread.AccessSession;
import com.panut.centralbanking.securitygateway.infrastructure.modelread.AccessSessionRepository;
import com.panut.centralbanking.securitygateway.infrastructure.security.access.AccessService;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.service.RedisConnectionHealthService;
import com.panut.centralbanking.securitygateway.infrastructure.security.redis.service.RedisConnectionService;
import com.panut.centralbanking.securitygateway.utils.RedisConnectionTest;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;


import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AccessServiceTest implements IntegrationDevTest {
    @MockitoSpyBean
    private ReactiveRedisTemplate<String, AccessSession> accessSessionTemplate;

    @MockitoBean
    private ReactiveValueOperations<String, AccessSession> reactiveValueOperations;

    @MockitoSpyBean
    private RedisConnectionHealthService healthService;

    @MockitoSpyBean
    private RedisConnectionService redisConnectionService;

    @MockitoSpyBean
    private AccessSessionRepository accessSessionRepository;

    @MockitoSpyBean
    private AccessService accessService;

    private String userId = SeededDatabase.ID_USER_1;

    private UserPrincipal userPrincipal(Long version) {
        return new UserPrincipal(List.of("USER"),
                "username")
                .withUserId(userId)
                .withVersion(version)
                .withSessionId(userId);
    }


    private void returnSecurityContext(Long version) {

        doReturn(Mono.just(userPrincipal(version)))
                .when(accessService)
                .getUserPrincipal();

    }

    private AccessSession accessSession(boolean expired,
                                        boolean sameUserId,
                                        Long accessSessionVersion) {
        var accessSession = AccessSession.builder()
                .expiresAt(
                        expired ? LocalDateTime.now().minusDays(1) : LocalDateTime.now()
                                .plusDays(1))
                .userId(sameUserId ? userId : userId + userId)
                .build();


        accessSession.setVersion(accessSessionVersion);


        doReturn(Mono.just(accessSession))
                .when(accessSessionRepository)
                .getForValidation(anyString());

        return accessSession;
    }


    @Test
    public void shouldValidateFallbackDuringFailure() {
        caseFallback(true);
    }

    @Test
    public void shouldValidateFallbackDueRedisFailure() {
        doReturn(Mono.empty())
                .when(redisConnectionService)
                        .get(anyString(), any(ReactiveRedisTemplate.class));

        caseFallback(false);


    }

    @Test
    public void shouldValidateFromRedis() {
        var access = accessSession(false, true, 0L);


        doReturn(Mono.just(access))
                .when(redisConnectionService)
                .get(anyString(), eq(accessSessionTemplate));


        StepVerifier.create(redisConnectionService.get("a", accessSessionTemplate))
                .assertNext(session ->
                        session.validated(userId, session.getVersion()))
                .verifyComplete();


    }




    private void caseFallback(boolean duringFailure) {
        RedisConnectionTest.returnConnectionStatus(duringFailure, healthService);
        returnSecurityContext(0L);
        var access = accessSession(false, true, 0L);

        StepVerifier.create(accessService.validate())
                .expectNext(access)
                .verifyComplete();

        verify(accessService).databaseSession(anyString());
    }
}
