package com.panut.centralbanking.authenticationservice.infrastructure.config.appsecuritycore;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.security.core")
@Data
public class SecurityCoreProperty {
    private String userServiceKey;
    private String securityGatewayServiceKey;
}
