package com.panut.centralbanking.securitygateway.infrastructure.security.filters.filter.components;

import com.panut.centralbanking.appcore.exceptions.Unauthorized;
import com.panut.centralbanking.securitygateway.infrastructure.modelread.AccessSession;
import com.panut.centralbanking.securitygateway.infrastructure.security.access.AccessService;
import com.panut.centralbanking.securitygateway.infrastructure.security.filters.headerwrapper.Forwarded;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.RateLimitingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class FilterComponent {
    private final RateLimitingService rateLimitingService;
    private final AccessService accessService;

    public FilterComponent(RateLimitingService rateLimitingService, AccessService accessService) {
        this.rateLimitingService = rateLimitingService;
        this.accessService = accessService;
    }


    public Mono<Void> rateLimiting(final Forwarded any) {
        return Mono.just(any)
                .doOnNext(a ->
                        log.info("before rateLimiting component"))
                .flatMap(forwarded -> {
                    if (!forwarded.hasUserPrincipal())
                        return rateLimitingService.rateLimit(
                                forwarded.getHostIp());

                    return rateLimitingService.rateLimit(
                            forwarded.getPossibleUserPrincipal().getUserId()
                    );
                })
                .doOnSuccess(a ->
                        log.info("rateLimiting component"));
    }


    public Mono<AccessSession> validateAccess(final Forwarded any) {
        return Mono.just(any)
                .doOnNext(a ->
                        log.info("before validateAccess component"))
                .flatMap(forwarded -> {
                    if (!forwarded.hasUserPrincipal())
                        return Mono.error(
                                () -> new Unauthorized("Forwarded does not have user."));

                    return accessService.validate(forwarded.getPossibleUserPrincipal());
                })
                .doOnSuccess(a ->
                        log.info("validateAccess component"));
    }


}
