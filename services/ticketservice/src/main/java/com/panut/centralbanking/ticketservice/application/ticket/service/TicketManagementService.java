package com.panut.centralbanking.ticketservice.application.ticket.service;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.ticketservice.api.request.TicketIdRequest;
import com.panut.centralbanking.ticketservice.api.request.TicketOpenRequest;
import com.panut.centralbanking.ticketservice.api.response.TicketManageResponse;
import com.panut.centralbanking.ticketservice.core.TicketStatus;
import reactor.core.publisher.Mono;

public interface TicketManagementService {
    Mono<CommonResult<TicketManageResponse>> manage(TicketIdRequest r,
                                                    TicketStatus toStatus);

    Mono<CommonResult<TicketManageResponse>> open(TicketOpenRequest r);
}
