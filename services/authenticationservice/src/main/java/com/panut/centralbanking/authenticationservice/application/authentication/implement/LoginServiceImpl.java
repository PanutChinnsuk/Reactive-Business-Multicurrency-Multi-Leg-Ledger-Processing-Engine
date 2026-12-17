package com.panut.centralbanking.authenticationservice.application.authentication.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.authenticationservice.api.request.LoginRequest;
import com.panut.centralbanking.authenticationservice.api.service.gateway.GatewayServiceController;
import com.panut.centralbanking.authenticationservice.api.service.gateway.request.CreateAccessRequest;
import com.panut.centralbanking.authenticationservice.api.service.gateway.response.CreateAccessResponse;
import com.panut.centralbanking.authenticationservice.api.service.user.UserServiceController;
import com.panut.centralbanking.authenticationservice.api.service.user.request.UserAuthorizeRequest;
import com.panut.centralbanking.authenticationservice.application.authentication.service.LoginService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class LoginServiceImpl implements LoginService {
    private final UserServiceController userServiceController;
    private final GatewayServiceController gatewayServiceController;

    public LoginServiceImpl(UserServiceController userServiceController,
                            GatewayServiceController gatewayServiceController) {
        this.userServiceController = userServiceController;
        this.gatewayServiceController = gatewayServiceController;
    }

    @Override
    public Mono<CommonResult<CreateAccessResponse>> login(final LoginRequest r) {
        return userServiceController
                .attemptAuthorize(UserAuthorizeRequest.fromLoginRequest(r))
                .flatMap(success ->
                        gatewayServiceController.createAccess(
                                new CreateAccessRequest(success.getUserId(),
                                        success.getUsername(),
                                        success.getUserRoles()))
                        )
                .map(response ->
                        new CommonResult<>(response))
                .doOnSuccess(a -> log
                        .info("Successfully login."))
                .doOnError(err ->
                        log.error("Failed to login, {}", err.getLocalizedMessage()));
    }
}
