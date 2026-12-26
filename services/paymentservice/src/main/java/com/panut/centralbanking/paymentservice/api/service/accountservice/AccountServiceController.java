package com.panut.centralbanking.paymentservice.api.service.accountservice;

import com.panut.centralbanking.appcore.client.Retrieves;
import com.panut.centralbanking.appcore.exceptions.NotFound;
import com.panut.centralbanking.appcore.servicemaps.map.AccountService;
import com.panut.centralbanking.paymentservice.api.service.accountservice.request.GetAccountIdFromNumbersRequest;
import com.panut.centralbanking.paymentservice.api.service.accountservice.request.GetAccountIdWithOwnershipRequest;
import com.panut.centralbanking.paymentservice.api.service.accountservice.response.AccountPaymentResponse;
import com.panut.centralbanking.paymentservice.api.service.accountservice.wrapper.GetAccountIdsFromNumbersRequestsWrapper;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@Service
public class AccountServiceController {
    private final WebClient accountServiceWebClient;
    private final Retry retry;
    public static final String registryName = "accountService";

    public AccountServiceController(WebClient accountServiceWebClient,
                                    RetryRegistry defaultRetryRegistry) {
        this.accountServiceWebClient = accountServiceWebClient;
        this.retry = defaultRetryRegistry.retry(registryName);
    }

    ParameterizedTypeReference<Map<String,String>> mapReturnValue =
            new ParameterizedTypeReference<Map<String, String>>() {};


    public Mono<AccountPaymentResponse> getAccountIdsFromNumbers(
            final GetAccountIdFromNumbersRequest r,
            final GetAccountIdWithOwnershipRequest ownershipR) {
        return Retrieves.doRequest(
                accountServiceWebClient,
                AccountService.GET_ACCOUNT_IDS_FROM_NUMBERS_FULL_PATH,
                new GetAccountIdsFromNumbersRequestsWrapper(r, ownershipR),
                NotFound.class,
                "getAccountIdsFromNumbers",
                AccountPaymentResponse.class)
                .transformDeferred(RetryOperator.of(retry));

    }

}
