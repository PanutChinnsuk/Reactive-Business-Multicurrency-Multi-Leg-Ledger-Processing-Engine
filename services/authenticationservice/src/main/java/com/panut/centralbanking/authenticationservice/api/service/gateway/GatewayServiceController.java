package com.panut.centralbanking.authenticationservice.api.service.gateway;

import com.panut.centralbanking.appcore.client.Retrieves;
import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.servicemaps.map.SecurityGatewayService;
import com.panut.centralbanking.authenticationservice.api.service.gateway.request.CreateAccessRequest;
import com.panut.centralbanking.authenticationservice.api.service.gateway.response.CreateAccessResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class GatewayServiceController {
    private final WebClient gatewayServiceWebClient;


    public GatewayServiceController(WebClient gatewayServiceWebClient) {
        this.gatewayServiceWebClient = gatewayServiceWebClient;
    }

    public Mono<CreateAccessResponse> createAccess(
            final CreateAccessRequest r) {
        return Retrieves
                .doRequest(gatewayServiceWebClient,
                        SecurityGatewayService.CREATE_ACCESS_FULL_PATH,
                        r,
                        BusinessException.class,
                        "createAccess",
                        CreateAccessResponse.class);
    }
}
