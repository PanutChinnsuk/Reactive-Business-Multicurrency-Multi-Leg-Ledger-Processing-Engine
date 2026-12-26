package com.panut.centralbanking.accountservice.application.accounts.accountprofile.service;

import com.panut.centralbanking.accountservice.api.request.GetAccountIdWithOwnershipRequest;
import com.panut.centralbanking.accountservice.api.request.serviceonly.GetAccountIdFromNumbersRequest;
import com.panut.centralbanking.accountservice.api.response.serviceonly.AccountPaymentResponse;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface AccountProfileQueryService {
    Mono<AccountPaymentResponse> getAccountIdsFromNumber(
            GetAccountIdFromNumbersRequest r,
            GetAccountIdWithOwnershipRequest rOwnership);
}
