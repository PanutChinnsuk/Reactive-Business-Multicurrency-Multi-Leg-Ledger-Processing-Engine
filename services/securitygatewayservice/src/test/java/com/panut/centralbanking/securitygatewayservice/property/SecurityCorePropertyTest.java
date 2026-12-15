package com.panut.centralbanking.securitygatewayservice.property;

import com.panut.centralbanking.securitygatewayservice.IntegrationDevTest;
import com.panut.centralbanking.securitygatewayservice.infrastructure.config.AppSecurityCoreProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class SecurityCorePropertyTest implements IntegrationDevTest {
    @Autowired
    private AppSecurityCoreProperty property;


    @Test
    public void shouldApplied() {
        Assertions.assertNotNull(property.getCustomerServiceKey());
    }
}
