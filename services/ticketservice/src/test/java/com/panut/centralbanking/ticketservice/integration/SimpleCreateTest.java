package com.panut.centralbanking.ticketservice.integration;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.ticketservice.IntegrationDev;
import com.panut.centralbanking.ticketservice.application.ticket.service.TicketCreateService;
import com.panut.centralbanking.ticketservice.core.TicketStatus;
import com.panut.centralbanking.ticketservice.core.TicketType;
import com.panut.centralbanking.ticketservice.infrastructure.repository.TicketRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.test.StepVerifier;

public class SimpleCreateTest implements IntegrationDev {
    @Autowired
    private TicketCreateService ticketCreateService;

    @Autowired
    private TicketRepository ticketRepository;


    @Test
    public void shouldPersist() {
        var customer = SeededDatabase.ID_CUSTOMER_1;
        var type = TicketType.SUPPORT;

        StepVerifier.create(ticketCreateService
                .openTicket(customer,
                        type)
                .flatMap(from ->
                        ticketRepository.findById(from.getId()))
        ).assertNext(a -> {
            Assertions.assertEquals(a.getCustomerId(), customer);
            Assertions.assertEquals(a.getTicketType(), type);
            Assertions.assertEquals(a.getTicketStatus(), TicketStatus.OPENED);
        }).verifyComplete();



    }
}
