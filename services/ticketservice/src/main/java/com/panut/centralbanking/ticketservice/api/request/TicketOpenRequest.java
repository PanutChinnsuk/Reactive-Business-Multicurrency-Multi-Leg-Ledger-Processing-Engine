package com.panut.centralbanking.ticketservice.api.request;

import com.panut.centralbanking.ticketservice.core.TicketType;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TicketOpenRequest {
    @NotBlank
    private String customerId;

    @NotBlank
    private TicketType ticketType;
}
