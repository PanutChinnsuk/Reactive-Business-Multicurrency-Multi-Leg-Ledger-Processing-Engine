package com.panut.centralbanking.securitygateway.infrastructure.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.security.core")
@Data
public class SecurityCoreProperty {
    private String apiKey;
}
