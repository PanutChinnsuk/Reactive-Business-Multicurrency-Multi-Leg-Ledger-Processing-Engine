package com.panut.centralbanking.paymentservice.infrastructure.config.appsecuritycore;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("app.security.core")
@Data
public class SecurityCoreProperty {
    private String accountServiceKey;
}
