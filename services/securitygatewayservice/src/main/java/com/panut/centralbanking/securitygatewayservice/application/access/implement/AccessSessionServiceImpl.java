package com.panut.centralbanking.securitygatewayservice.application.access.implement;

import com.panut.centralbanking.securitygatewayservice.api.request.CreateAccessRequest;
import com.panut.centralbanking.securitygatewayservice.api.response.CreateAccessResponse;
import com.panut.centralbanking.securitygatewayservice.api.service.customer.CustomerServiceController;
import com.panut.centralbanking.securitygatewayservice.api.service.customer.request.GetCustomerIdFromUserIdRequest;
import com.panut.centralbanking.securitygatewayservice.application.access.AccessSessionRepositoryManager;
import com.panut.centralbanking.securitygatewayservice.application.access.service.AccessSessionService;
import com.panut.centralbanking.securitygatewayservice.application.refresh.service.RefreshSessionCreateService;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.JwtService;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.AccessProperty;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.result.Expiries;
import com.panut.centralbanking.securitygatewayservice.infrastructure.model.AccessSession;
import com.panut.centralbanking.securitygatewayservice.infrastructure.model.RefreshSession;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;


@Getter
class AuthorizationSessions {
    private AccessSession accessSession;
    private RefreshSession refreshSession;


    public Mono<AuthorizationSessions> accessSession(final AccessSession accessSession) {
        this.accessSession = accessSession;

        return Mono.just(this);
    }

    public Mono<AuthorizationSessions> refreshSession(final RefreshSession refreshSession) {
        this.refreshSession = refreshSession;

        return Mono.just(this);
    }
}

@Service
@Slf4j
@Transactional(propagation = Propagation.REQUIRED)
public class AccessSessionServiceImpl implements AccessSessionService {
    private final AccessSessionRepositoryManager manager;
    private final AccessProperty property;
    private final JwtService jwtService;
    private final RefreshSessionCreateService refreshSessionCreateService;
    private final CustomerServiceController customerServiceController;

    public AccessSessionServiceImpl(AccessSessionRepositoryManager manager,
                                    AccessProperty property,
                                    JwtService jwtService,
                                    RefreshSessionCreateService refreshSessionCreateService,
                                    CustomerServiceController customerServiceController) {
        this.manager = manager;
        this.property = property;
        this.jwtService = jwtService;
        this.refreshSessionCreateService = refreshSessionCreateService;
        this.customerServiceController = customerServiceController;
    }

    @Override
    public Mono<CreateAccessResponse> createAccess(final CreateAccessRequest r) {
        return Mono.defer(() -> {
            var expiries = property.getExpiries();
            var userId = r.getUserId();
            var customerIdRequest = new GetCustomerIdFromUserIdRequest(userId);

            return createAuthorizationSessions(r, expiries)
                    .doOnNext(a -> log.info("created server access"))
                    .flatMap(sessions ->
                            Mono.zip(
                                    customerServiceController
                                            .getCustomerIdFromUserId(customerIdRequest)
                                            .flatMap(customerId ->
                                                    jwtService.createAccess(
                                                            sessions.getAccessSession(),
                                                            r,
                                                            expiries,
                                                            customerId)),
                                    jwtService.createRefresh(sessions.getRefreshSession(),
                                            expiries)
                            )
                    );
                })
                .doOnNext(tuple -> log.info("created tokens"))
                .map(tuple ->
                        new CreateAccessResponse(tuple.getT1(),
                                tuple.getT2()))
                .doOnSuccess(a ->
                        log.info("Successfully created access session."))
                .doOnError(err ->
                        log.error("Failed to create access session, {}",
                                err.getLocalizedMessage()));
    }



    public Mono<AuthorizationSessions> createAuthorizationSessions(
            final CreateAccessRequest r,
            final Expiries expiries) {
        return Mono.defer(() -> {
            return manager.save(AccessSession.builder()
                            .userId(r.getUserId())
                            .expiresAt(expiries.server())
                            .build())
                    .flatMap(accessSession ->
                            new AuthorizationSessions().accessSession(accessSession));
        }).flatMap(authorizationSessions -> refreshSessionCreateService
                .createRefreshSession(authorizationSessions.getAccessSession())
                .flatMap(authorizationSessions::refreshSession)
        ).doOnNext(a -> log.info("AuthorizationSessions with " +
                "access and refresh."));
    }




}
