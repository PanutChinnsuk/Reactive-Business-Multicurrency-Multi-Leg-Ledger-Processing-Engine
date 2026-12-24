package com.panut.centralbanking.ticketservice.infrastructure.repository;

import com.panut.centralbanking.ticketservice.infrastructure.model.Ticket;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface TicketRepository extends ReactiveCrudRepository<Ticket,String> {
}
