package com.panut.centralbanking.securitygateway.property;

import com.panut.centralbanking.securitygateway.IntegrationDevTest;
import com.panut.centralbanking.securitygateway.infrastructure.property.SecurityCoreProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class SecurityCorePropertyTest implements IntegrationDevTest {
    @Autowired
    private SecurityCoreProperty property;


    @Test
    public void shouldApplied() {
        Assertions.assertNotNull(property.getApiKey());
    }
}
