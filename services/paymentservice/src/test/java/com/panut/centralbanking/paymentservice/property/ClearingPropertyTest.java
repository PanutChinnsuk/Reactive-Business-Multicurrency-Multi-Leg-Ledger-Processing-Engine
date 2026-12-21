package com.panut.centralbanking.paymentservice.property;


import com.panut.centralbanking.paymentservice.IntegrationDevTest;
import com.panut.centralbanking.paymentservice.application.property.EventClearingProperty;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class ClearingPropertyTest implements IntegrationDevTest {
    @Autowired
    private EventClearingProperty property;


    @Test
    public void shouldApplied() {
        Assertions.assertTrue(property.getScheduleMilliOffset() > 0);
        Assertions.assertTrue(property.getSizeLimit() > 0);
        Assertions.assertTrue(property.getScheduleMinutes() > 0);
    }
}
