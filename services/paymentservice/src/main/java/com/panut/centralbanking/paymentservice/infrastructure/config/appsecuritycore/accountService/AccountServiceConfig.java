package com.panut.centralbanking.paymentservice.infrastructure.config.appsecuritycore.accountService;


import com.panut.centralbanking.appcore.servicemaps.map.AccountService;
import com.panut.centralbanking.appsecuritycore.config.ServiceSignatureConfig;
import com.panut.centralbanking.appsecuritycore.core.ServiceSignatureConfigSecurityContext;
import com.panut.centralbanking.appsecuritycore.servicesecurity.signaturegenerator.ServiceSignature;
import com.panut.centralbanking.appsecuritycore.signature.webclient.ServiceSignatureWebClient;

import com.panut.centralbanking.paymentservice.infrastructure.config.appsecuritycore.SecurityCoreProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AccountServiceConfig {
    private final SecurityCoreProperty property;

    public AccountServiceConfig(SecurityCoreProperty property) {
        this.property = property;
    }

    @Bean
    public ServiceSignatureConfig accountServiceSignatureConfig(
            ServiceSignatureConfigSecurityContext context
    ) {
        return ServiceSignatureConfig.builder()
                .ServiceSignatureConfigSecurityContext(context)
                .serviceAuthorities(AccountService.GET_ACCOUNT_IDS_FROM_NUMBERS_METHOD)
                .optionalName("ACCOUNT SERVICE SIGNATURE")
                .renewMinutes(1)
                .betweenServicesSecretKey(property.getAccountServiceKey())
                .build();
    }

    @Bean
    public ServiceSignature accountServiceSignature(ServiceSignatureConfig accountServiceSignatureConfig) {
        return new ServiceSignature(accountServiceSignatureConfig);
    }


    @Bean
    public WebClient accountServiceWebClient(ServiceSignature accountServiceSignature,
                                             WebClient.Builder builder) {
        return new ServiceSignatureWebClient(accountServiceSignature, builder).create();
    }

}
