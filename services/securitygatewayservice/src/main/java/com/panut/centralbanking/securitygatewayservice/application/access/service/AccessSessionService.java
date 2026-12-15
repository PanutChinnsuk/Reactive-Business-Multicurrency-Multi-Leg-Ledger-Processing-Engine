package com.panut.centralbanking.securitygatewayservice.application.access.service;

import com.panut.centralbanking.securitygatewayservice.api.request.CreateAccessRequest;
import com.panut.centralbanking.securitygatewayservice.api.response.CreateAccessResponse;
import reactor.core.publisher.Mono;

public interface AccessSessionService {
    public Mono<CreateAccessResponse> createAccess(CreateAccessRequest r);
}
