package com.panut.centralbanking.paymentservice.application.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Component("eventClearingProperty")
@ConfigurationProperties(prefix = "app.events.payments.clearing")
@Data
public class EventClearingProperty {
    private int scheduleMinutes;
    private int scheduleMilliOffset;
    private int sizeLimit;


}
