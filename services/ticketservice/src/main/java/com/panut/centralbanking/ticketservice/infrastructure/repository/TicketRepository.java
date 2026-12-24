package com.panut.centralbanking.ticketservice.infrastructure.repository;

import com.panut.centralbanking.ticketservice.core.TicketStatus;
import com.panut.centralbanking.ticketservice.infrastructure.model.Ticket;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface TicketRepository extends ReactiveCrudRepository<Ticket,String> {


    @Query("""
            SELECT t.* FROM tickets t
            WHERE t.id = :ticketId AND
            t.status = :status FOR UPDATE
            """)
    Mono<Ticket> findByIdWithTicketStatus(@Param("ticketId") String ticketId,
                                          @Param("status") TicketStatus ticketStatus);
}
