package com.panut.centralbanking.authenticationservice.api.controller;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.authenticationservice.api.request.LoginRequest;
import com.panut.centralbanking.authenticationservice.api.service.gateway.response.CreateAccessResponse;
import com.panut.centralbanking.authenticationservice.application.authentication.service.LoginService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1")
public class LoginController {
    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }


    @PostMapping("/login")
    public Mono<ResponseEntity<CommonResult<CreateAccessResponse>>>
    login(@RequestBody @Valid LoginRequest r) {
        return loginService.login(r)
                .map(result ->
                        new ResponseEntity<>(result,
                                HttpStatus.OK));
    }
}
