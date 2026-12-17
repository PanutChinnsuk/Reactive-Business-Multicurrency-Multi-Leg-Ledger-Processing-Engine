package com.panut.centralbanking.userservice.api.controller.service;

import com.panut.centralbanking.appcore.servicemaps.InternalServiceMapping;
import com.panut.centralbanking.appcore.servicemaps.map.UserService;
import com.panut.centralbanking.appsecuritycore.servicesecurity.aspect.annotations.ServiceHasAuthorityExpectsMono;
import com.panut.centralbanking.userservice.api.request.UserAuthorizeRequest;
import com.panut.centralbanking.userservice.api.response.UserAuthorizedResponse;
import com.panut.centralbanking.userservice.application.user.service.UserAuthorizeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(InternalServiceMapping.API)
public class UserAuthorizeServiceController {
    private final UserAuthorizeService userAuthorizeService;

    public UserAuthorizeServiceController(UserAuthorizeService userAuthorizeService) {
        this.userAuthorizeService = userAuthorizeService;
    }


    @PostMapping(UserService.AUTHORIZE_METHOD)
    @ServiceHasAuthorityExpectsMono(UserService.AUTHORIZE_METHOD)
    public Mono<UserAuthorizedResponse> attemptAuthorize(
            @RequestBody @Valid UserAuthorizeRequest r) {
        return userAuthorizeService.attemptAuthorize(r);
    }
}
