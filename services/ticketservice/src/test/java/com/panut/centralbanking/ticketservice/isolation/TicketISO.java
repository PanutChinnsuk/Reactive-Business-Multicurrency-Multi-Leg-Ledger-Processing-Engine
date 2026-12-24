package com.panut.centralbanking.ticketservice.isolation;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.ticketservice.core.TicketStatus;
import com.panut.centralbanking.ticketservice.core.TicketType;
import com.panut.centralbanking.ticketservice.infrastructure.model.Ticket;
import com.panut.centralbanking.ticketservice.infrastructure.repository.TicketRepository;
import org.springframework.stereotype.Component;

@Component
public class TicketISO {
    private final TicketRepository repository;

    public TicketISO(TicketRepository repository) {
        this.repository = repository;
    }

    private String customer = SeededDatabase.ID_CUSTOMER_1;

    public Ticket ticket(TicketType ticketType) {
        var ticket = Ticket.builder()
                .ticketType(ticketType)
                .customerId(customer)
                .build();


        return repository.save(ticket).block();
    }
}
