package com.panut.centralbanking.ticketservice.application.ticket.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.ticketservice.api.request.TicketIdRequest;
import com.panut.centralbanking.ticketservice.api.request.TicketOpenRequest;
import com.panut.centralbanking.ticketservice.api.response.TicketManageResponse;
import com.panut.centralbanking.ticketservice.application.ticket.TicketRepositoryManager;
import com.panut.centralbanking.ticketservice.application.ticket.query.TicketQuery;
import com.panut.centralbanking.ticketservice.application.ticket.service.TicketManagementService;
import com.panut.centralbanking.ticketservice.core.TicketStatus;
import com.panut.centralbanking.ticketservice.infrastructure.model.Ticket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class TicketManagementServiceImpl implements TicketManagementService {
    private final TicketQuery ticketQuery;
    private final TicketRepositoryManager manager;

    public TicketManagementServiceImpl(TicketQuery ticketQuery,
                                       TicketRepositoryManager manager) {
        this.ticketQuery = ticketQuery;
        this.manager = manager;
    }

    @Override
    public Mono<CommonResult<TicketManageResponse>> manage(final TicketIdRequest r,
                                                           final TicketStatus toStatus) {
        return ticketQuery.findByIdWithStatus(r.getTicketId(),
                TicketStatus.OPENED)
                .flatMap(ticket -> manager
                        .save(ticket.changeStatus(toStatus)))
                .map(TicketManageResponse::fromTicket)
                .map(response -> new CommonResult<>(response))
                .doOnSuccess(a ->
                        log.info("Successfully managed ticket with status, {}",
                                toStatus))
                .doOnError(err ->
                        log.info("Failed to manage ticket, {}", err.getLocalizedMessage()));
    }

    @Override
    public Mono<CommonResult<TicketManageResponse>> open(final TicketOpenRequest r) {
        return manager.save(
                Ticket.builder()
                        .customerId(r.getCustomerId())
                        .ticketType(r.getTicketType())
                        .build())
                .map(TicketManageResponse::fromTicket)
                .map(response ->
                        new CommonResult<>(response))
                .doOnSuccess(a ->
                        log.info("SUccessfully opened ticket for {}, {}",
                                r.getCustomerId(), r.getTicketType()))
                .doOnError(err ->
                        log.error("Failed to open ticket, {}",
                                err.getLocalizedMessage()));
    }
}
