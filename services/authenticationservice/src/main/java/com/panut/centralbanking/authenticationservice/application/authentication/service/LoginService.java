package com.panut.centralbanking.authenticationservice.application.authentication.service;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.authenticationservice.api.request.LoginRequest;
import com.panut.centralbanking.authenticationservice.api.service.gateway.response.CreateAccessResponse;
import reactor.core.publisher.Mono;

public interface LoginService {
    Mono<CommonResult<CreateAccessResponse>> login(LoginRequest r);
}
