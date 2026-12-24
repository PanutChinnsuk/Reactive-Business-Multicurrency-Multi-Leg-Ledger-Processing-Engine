package com.panut.centralbanking.ticketservice.api.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.panut.centralbanking.ticketservice.core.TicketStatus;
import com.panut.centralbanking.ticketservice.core.TicketType;
import com.panut.centralbanking.ticketservice.infrastructure.model.Ticket;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class TicketManageResponse {
    private String ticketId;
    private TicketType ticketType;
    private TicketStatus ticketStatus;


    @JsonIgnore
    public static TicketManageResponse fromTicket(final Ticket ticket) {
        return new TicketManageResponse(ticket.getId(),
                ticket.getTicketType(),
                ticket.getTicketStatus());
    }
}
