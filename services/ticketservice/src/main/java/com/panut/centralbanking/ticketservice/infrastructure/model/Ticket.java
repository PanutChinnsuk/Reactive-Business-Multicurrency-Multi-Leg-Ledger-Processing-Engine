package com.panut.centralbanking.ticketservice.infrastructure.model;

import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import com.panut.centralbanking.appR2dbccore.persistence.VersionedUUIDStringEntity;
import com.panut.centralbanking.ticketservice.core.TicketStatus;
import com.panut.centralbanking.ticketservice.core.TicketType;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("tickets")
@NoArgsConstructor
@Getter
public class Ticket extends VersionedUUIDStringEntity {
    @Column("customer_id")
    private String customerId;

    @Column("type")
    private TicketType ticketType;

    @Column("status")
    private TicketStatus ticketStatus;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Builder
    public Ticket(String customerId, TicketType ticketType) {
        this.customerId = customerId;
        this.ticketType = ticketType;

        this.ticketStatus = TicketStatus.OPENED;
        setInsert();
    }

    public Ticket changeStatus(final TicketStatus ticketStatus) {
        this.ticketStatus = ticketStatus;
        return this;
    }
}
