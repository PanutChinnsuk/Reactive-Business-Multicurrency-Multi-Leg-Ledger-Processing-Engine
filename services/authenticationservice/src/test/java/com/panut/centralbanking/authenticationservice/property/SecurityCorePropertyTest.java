package com.panut.centralbanking.authenticationservice.property;


import com.panut.centralbanking.authenticationservice.IntegrationDevTest;
import com.panut.centralbanking.authenticationservice.infrastructure.config.appsecuritycore.SecurityCoreProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class SecurityCorePropertyTest implements IntegrationDevTest {
    @Autowired
    private SecurityCoreProperty property;


    @Test
    public void shouldApplied() {
        Assertions.assertNotNull(property.getSecurityGatewayServiceKey());
        Assertions.assertNotNull(property.getUserServiceKey());
    }
}
