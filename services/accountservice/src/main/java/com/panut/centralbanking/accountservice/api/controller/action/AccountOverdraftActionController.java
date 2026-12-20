package com.panut.centralbanking.accountservice.api.controller.action;

import com.panut.centralbanking.accountservice.api.request.useronly.AuthorizedAccountOverdraftIssueRequest;
import com.panut.centralbanking.accountservice.application.accounts.accountoverdraft.service.AccountOverdraftService;
import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.aspect.annotations.ValidateMatchedOperationKeyExpectsMono;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/action/v1")
@PreAuthorize("hasAnyAuthority('ADMIN')")
public class AccountOverdraftActionController {
    private final AccountOverdraftService accountOverdraftService;

    public AccountOverdraftActionController(AccountOverdraftService accountOverdraftService) {
        this.accountOverdraftService = accountOverdraftService;
    }


    @PostMapping("/overdraft")
    @ValidateMatchedOperationKeyExpectsMono(operationKey = "default")
    public Mono<ResponseEntity<CommonResult>> overdraft(
            AuthorizedAccountOverdraftIssueRequest r) {
        return accountOverdraftService.overdraft(r.getAccountOverdraftCreateData())
                .map(result ->
                        new ResponseEntity<>(result, HttpStatus.OK));
    }
}
