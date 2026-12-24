package com.panut.centralbanking.ticketservice.application.ticket;

import com.panut.centralbanking.ticketservice.infrastructure.model.Ticket;
import com.panut.centralbanking.ticketservice.infrastructure.repository.TicketRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class TicketRepositoryManager {
    private final TicketRepository ticketRepository;


    public TicketRepositoryManager(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public Mono<Ticket> save(final Ticket ticket) {
        return ticketRepository.save(ticket);
    }
}
