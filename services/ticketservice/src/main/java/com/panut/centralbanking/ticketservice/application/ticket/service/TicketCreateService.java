package com.panut.centralbanking.ticketservice.application.ticket.service;

import com.panut.centralbanking.ticketservice.application.ticket.TicketRepositoryManager;
import com.panut.centralbanking.ticketservice.core.TicketType;
import com.panut.centralbanking.ticketservice.infrastructure.model.Ticket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class TicketCreateService {
    private final TicketRepositoryManager ticketRepositoryManager;

    public TicketCreateService(TicketRepositoryManager ticketRepositoryManager) {
        this.ticketRepositoryManager = ticketRepositoryManager;
    }


    public Mono<Ticket> openTicket(final String customerId,
                                   final TicketType ticketType) {
        return ticketRepositoryManager.save(
                Ticket.builder()
                        .customerId(customerId)
                        .ticketType(ticketType)
                        .build())
                .doOnSuccess(a ->
                        log.info("Created ticket."));
    }
}
