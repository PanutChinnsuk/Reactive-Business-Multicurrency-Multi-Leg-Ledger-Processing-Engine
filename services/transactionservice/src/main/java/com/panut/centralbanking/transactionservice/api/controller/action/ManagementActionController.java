package com.panut.centralbanking.transactionservice.api.controller.action;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appcore.rest.ResponseWrappers;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.user.manage.TransactionIdRequest;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.TransactionManagePipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransactionManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/transaction/v1/manage")
@PreAuthorize("hasAnyAuthority('ADMIN')")
public class ManagementActionController {
    private final TransactionManagementService managementService;

    public ManagementActionController(TransactionManagementService managementService) {
        this.managementService = managementService;
    }



    @PostMapping("/authorize")
    public Mono<ResponseEntity<CommonResult<TransactionManagePipelineResult>>>
    authorize(@RequestBody @Valid TransactionIdRequest r,
              @RequestBody @Valid OperationSecurityRequest securityRequest) {
        return managementService.authorize(r, new OperationSecurityRequest())
                .map(ResponseWrappers::wrapResponseEntity);
    }

    @PostMapping("/post")
    public Mono<ResponseEntity<CommonResult<TransactionManagePipelineResult>>>
    post(@RequestBody @Valid TransactionIdRequest r,
         @RequestBody @Valid OperationSecurityRequest securityRequest) {
        return managementService.post(r, new OperationSecurityRequest())
                .map(ResponseWrappers::wrapResponseEntity);
    }

    @PostMapping("/reverse")
    public Mono<ResponseEntity<CommonResult<TransactionManagePipelineResult>>>
    reverse(@RequestBody @Valid TransactionIdRequest r,
         @RequestBody @Valid OperationSecurityRequest securityRequest) {
        return managementService.reverse(r, new OperationSecurityRequest())
                .map(ResponseWrappers::wrapResponseEntity);
    }

    @PostMapping("/cancel")
    public Mono<ResponseEntity<CommonResult<TransactionManagePipelineResult>>>
    cancel(@RequestBody @Valid TransactionIdRequest r,
          @RequestBody @Valid OperationSecurityRequest securityRequest) {
        return managementService.cancel(r, new OperationSecurityRequest())
                .map(ResponseWrappers::wrapResponseEntity);
    }

    @PostMapping("/clone")
    public Mono<ResponseEntity<CommonResult<TransactionCreationPipelineResult>>>
    clone(@RequestBody @Valid TransactionIdRequest r,
         @RequestBody @Valid OperationSecurityRequest securityRequest) {
        return managementService.clone(r, new OperationSecurityRequest())
                .map(ResponseWrappers::wrapResponseEntity);
    }
}
