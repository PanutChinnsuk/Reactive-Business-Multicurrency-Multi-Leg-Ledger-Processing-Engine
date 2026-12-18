package com.panut.centralbanking.accountservice.application.accounts.accountprofile.service;

import com.panut.centralbanking.accountservice.api.request.GetAccountIdWithOwnershipRequest;
import com.panut.centralbanking.accountservice.api.request.serviceonly.GetAccountIdFromNumbersRequest;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface AccountProfileQueryService {
    Mono<Map<String,String>> getAccountIdsFromNumber(
            GetAccountIdFromNumbersRequest r,
            GetAccountIdWithOwnershipRequest rOwnership);
}
