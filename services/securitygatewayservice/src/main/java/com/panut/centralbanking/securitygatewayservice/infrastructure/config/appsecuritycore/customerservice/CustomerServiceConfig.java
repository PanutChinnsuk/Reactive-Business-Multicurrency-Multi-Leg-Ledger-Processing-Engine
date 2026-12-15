package com.panut.centralbanking.securitygatewayservice.infrastructure.config.appsecuritycore.customerservice;


import com.panut.centralbanking.appcore.servicemaps.map.AccountService;
import com.panut.centralbanking.appcore.servicemaps.map.CustomerService;
import com.panut.centralbanking.appsecuritycore.config.ServiceSignatureConfig;
import com.panut.centralbanking.appsecuritycore.core.ServiceSignatureConfigSecurityContext;
import com.panut.centralbanking.appsecuritycore.servicesecurity.signaturegenerator.ServiceSignature;
import com.panut.centralbanking.appsecuritycore.signature.webclient.ServiceSignatureWebClient;
import com.panut.centralbanking.securitygatewayservice.infrastructure.config.AppSecurityCoreProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class CustomerServiceConfig {
    private final AppSecurityCoreProperty property;

    public CustomerServiceConfig(AppSecurityCoreProperty property) {
        this.property = property;
    }

    @Bean
    public ServiceSignatureConfig customerServiceSignatureConfig(
            ServiceSignatureConfigSecurityContext context
    ) {
        return ServiceSignatureConfig.builder()
                .ServiceSignatureConfigSecurityContext(context)
                .serviceAuthorities(CustomerService.GET_CUSTOMER_ID_FROM_USER_ID_METHOD)
                .optionalName("CUSTOMER SERVICE SIGNATURE")
                .renewMinutes(1)
                .betweenServicesSecretKey(property.getCustomerServiceKey())
                .build();
    }

    @Bean
    public ServiceSignature customerServiceSignature(ServiceSignatureConfig customerServiceSignatureConfig) {
        return new ServiceSignature(customerServiceSignatureConfig);
    }


    @Bean
    public WebClient customerServiceWebClient(ServiceSignature customerServiceSignature,
                                             WebClient.Builder builder) {
        return new ServiceSignatureWebClient(customerServiceSignature, builder).create();
    }

}
