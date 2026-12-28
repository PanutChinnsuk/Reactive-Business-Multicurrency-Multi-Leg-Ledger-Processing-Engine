package com.panut.centralbanking.ticketservice.api.controller.action;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appcore.rest.ResponseWrappers;
import com.panut.centralbanking.ticketservice.api.request.TicketIdRequest;
import com.panut.centralbanking.ticketservice.api.request.TicketOpenRequest;
import com.panut.centralbanking.ticketservice.api.response.TicketManageResponse;
import com.panut.centralbanking.ticketservice.application.ticket.service.TicketManagementService;
import com.panut.centralbanking.ticketservice.core.TicketStatus;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/ticket/v1/manage")
@PreAuthorize("hasAnyAuthority('ADMIN')")
public class ManagementActionController {
    private final TicketManagementService managementService;

    public ManagementActionController(TicketManagementService managementService) {
        this.managementService = managementService;
    }

    @PostMapping("/open")
    public Mono<ResponseEntity<CommonResult<TicketManageResponse>>> complete(
            @RequestBody @Valid TicketOpenRequest r) {
        return managementService.open(r)
                .map(ResponseWrappers::wrapResponseEntity);
    }



    @PostMapping("/complete")
    public Mono<ResponseEntity<CommonResult<TicketManageResponse>>> complete(
            @RequestBody @Valid TicketIdRequest r) {
        return managementService.manage(r, TicketStatus.CLOSED)
                .map(ResponseWrappers::wrapResponseEntity);
    }


    @PostMapping("/hold")
    public Mono<ResponseEntity<CommonResult<TicketManageResponse>>> hold(
            @RequestBody @Valid TicketIdRequest r) {
        return managementService.manage(r, TicketStatus.REVIEWING)
                .map(ResponseWrappers::wrapResponseEntity);
    }
}
