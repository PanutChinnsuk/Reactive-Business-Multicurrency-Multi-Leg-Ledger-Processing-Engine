package com.panut.centralbanking.authenticationservice.api.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class UserServiceController {
    private final WebClient userServiceWebClient;

    public UserServiceController(WebClient userServiceWebClient) {
        this.userServiceWebClient = userServiceWebClient;
    }
}
