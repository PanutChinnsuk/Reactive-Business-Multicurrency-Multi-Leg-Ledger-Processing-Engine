package com.panut.centralbanking.accountservice.application.accounts.accountoverdraft.service;

import com.panut.centralbanking.accountservice.api.request.serviceonly.OverdraftLookupRequest;
import com.panut.centralbanking.accountservice.api.response.serviceonly.OverdraftLookupResponse;
import reactor.core.publisher.Mono;

public interface AccountOverdraftLookupService {
    public Mono<OverdraftLookupResponse> lookup(OverdraftLookupRequest r);
}
