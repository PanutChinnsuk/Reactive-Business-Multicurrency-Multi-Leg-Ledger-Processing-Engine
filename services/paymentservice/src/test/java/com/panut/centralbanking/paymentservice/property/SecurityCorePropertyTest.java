package com.panut.centralbanking.paymentservice.property;

import com.panut.centralbanking.paymentservice.IntegrationDevTest;
import com.panut.centralbanking.paymentservice.infrastructure.config.appsecuritycore.SecurityCoreProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class SecurityCorePropertyTest implements IntegrationDevTest {
    @Autowired
    private SecurityCoreProperty property;


    @Test
    public void shouldApplied() {
        Assertions.assertNotNull(property.getAccountServiceKey());
    }
}
