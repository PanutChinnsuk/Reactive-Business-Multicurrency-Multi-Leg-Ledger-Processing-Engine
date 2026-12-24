package com.panut.centralbanking.ticketservice.integration;

import com.panut.centralbanking.ticketservice.IntegrationDev;
import com.panut.centralbanking.ticketservice.api.request.TicketIdRequest;
import com.panut.centralbanking.ticketservice.application.ticket.implement.TicketManagementServiceImpl;
import com.panut.centralbanking.ticketservice.core.TicketStatus;
import com.panut.centralbanking.ticketservice.core.TicketType;
import com.panut.centralbanking.ticketservice.infrastructure.repository.TicketRepository;
import com.panut.centralbanking.ticketservice.isolation.TicketISO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import reactor.test.StepVerifier;


public class TicketManagementServiceTest implements IntegrationDev {
    @Autowired
    private TicketISO iso;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private TicketManagementServiceImpl ticketManagementService;

    @Test
    public void shouldCompleted() {
        var ticket = iso.ticket(TicketType.SUPPORT);

        StepVerifier.create(ticketManagementService.manage(
                new TicketIdRequest(ticket.getId()),
                TicketStatus.CLOSED)
                .flatMap(a ->
                        ticketRepository.findById(ticket.getId()))
        ).assertNext(a -> {

            Assertions.assertEquals(TicketStatus.CLOSED, a.getTicketStatus());
        }).verifyComplete();
    }
}
