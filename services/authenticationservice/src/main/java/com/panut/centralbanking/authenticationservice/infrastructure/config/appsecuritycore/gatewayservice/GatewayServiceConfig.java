package com.panut.centralbanking.authenticationservice.infrastructure.config.appsecuritycore.gatewayservice;

import com.panut.centralbanking.appcore.servicemaps.map.SecurityGatewayService;
import com.panut.centralbanking.appcore.servicemaps.map.UserService;
import com.panut.centralbanking.appsecuritycore.config.ServiceSignatureConfig;
import com.panut.centralbanking.appsecuritycore.core.ServiceSignatureConfigSecurityContext;
import com.panut.centralbanking.appsecuritycore.servicesecurity.signaturegenerator.ServiceSignature;
import com.panut.centralbanking.appsecuritycore.signature.webclient.ServiceSignatureWebClient;
import com.panut.centralbanking.authenticationservice.infrastructure.config.appsecuritycore.SecurityCoreProperty;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class GatewayServiceConfig {
    private final SecurityCoreProperty property;

    public GatewayServiceConfig(SecurityCoreProperty property) {
        this.property = property;
    }


    @Bean
    public ServiceSignatureConfig gatewayServiceSignatureConfig(
            ServiceSignatureConfigSecurityContext context
    ) {
        return ServiceSignatureConfig.builder()
                .ServiceSignatureConfigSecurityContext(context)
                .serviceAuthorities(SecurityGatewayService
                        .CREATE_ACCESS_METHOD)
                .renewMinutes(1)
                .betweenServicesSecretKey(property.getSecurityGatewayServiceKey())
                .build();
    }

    @Bean
    public ServiceSignature gatewayServiceSignature(
            ServiceSignatureConfig gatewayServiceSignatureConfig) {
        return new ServiceSignature(gatewayServiceSignatureConfig);
    }


    @Bean
    public WebClient gatewayServiceWebClient(ServiceSignature gatewayServiceSignature,
                                          WebClient.Builder builder) {
        return new ServiceSignatureWebClient(gatewayServiceSignature,
                builder).create();
    }
}
