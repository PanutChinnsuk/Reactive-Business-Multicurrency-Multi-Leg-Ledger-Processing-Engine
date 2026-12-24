package com.panut.centralbanking.ticketservice.application.ticket.query;

import com.panut.centralbanking.appcore.exceptions.NotFound;
import com.panut.centralbanking.ticketservice.core.TicketStatus;
import com.panut.centralbanking.ticketservice.infrastructure.model.Ticket;
import com.panut.centralbanking.ticketservice.infrastructure.repository.TicketRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class TicketQuery {
    private final TicketRepository ticketRepository;

    public TicketQuery(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }



    public Mono<Ticket> findByIdWithStatus(final String ticketId,
                               final TicketStatus ticketStatus) {
        return ticketRepository
                .findByIdWithTicketStatus(ticketId, ticketStatus)
                .switchIfEmpty(
                        Mono.error(() -> new NotFound(
                                "Ticket by id of " + ticketId + " not found " +
                                        "by status of " + ticketStatus
                        ))
                );
    }
}
