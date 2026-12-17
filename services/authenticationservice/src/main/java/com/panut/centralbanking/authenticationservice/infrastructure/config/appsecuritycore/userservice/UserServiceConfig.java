package com.panut.centralbanking.authenticationservice.infrastructure.config.appsecuritycore.userservice;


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
public class UserServiceConfig {
    private final SecurityCoreProperty property;

    public UserServiceConfig(SecurityCoreProperty property) {
        this.property = property;
    }


    @Bean
    public ServiceSignatureConfig userServiceSignatureConfig(
            ServiceSignatureConfigSecurityContext context
    ) {
        return ServiceSignatureConfig.builder()
                .ServiceSignatureConfigSecurityContext(context)
                .serviceAuthorities(UserService.AUTHORIZE_METHOD)
                .renewMinutes(1)
                .betweenServicesSecretKey(property.getUserServiceKey())
                .build();
    }

    @Bean
    public ServiceSignature userServiceSignature(
            ServiceSignatureConfig userServiceSignatureConfig) {
        return new ServiceSignature(userServiceSignatureConfig);
    }


    @Bean
    public WebClient userServiceWebClient(ServiceSignature userServiceSignature,
                                             WebClient.Builder builder) {
        return new ServiceSignatureWebClient(userServiceSignature,
                builder).create();
    }

}
