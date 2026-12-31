package com.panut.centralbanking.cardservice.property;

import com.panut.centralbanking.cardservice.IntegrationDevTest;
import com.panut.centralbanking.cardservice.application.property.CardProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class CardPropertyTest implements IntegrationDevTest {
    @Autowired
    private CardProperty property;



    @Test
    public void shouldApplied() {
        Assertions.assertTrue(property.getExpireYears() > 0);
        Assertions.assertTrue(property.getCurrentEncryptionVersion() > 0);
        Assertions.assertFalse(property.getEncryptionVersion().isEmpty());
        Assertions.assertTrue(property.getEncryptionVersion().size() >= 2);
    }
}
