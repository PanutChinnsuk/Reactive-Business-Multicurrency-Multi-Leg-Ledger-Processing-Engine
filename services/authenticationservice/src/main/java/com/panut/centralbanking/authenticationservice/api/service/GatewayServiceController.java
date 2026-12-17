package com.panut.centralbanking.authenticationservice.api.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class GatewayServiceController {
    private final WebClient gatewayServiceWebClient;


    public GatewayServiceController(WebClient gatewayServiceWebClient) {
        this.gatewayServiceWebClient = gatewayServiceWebClient;
    }
}
