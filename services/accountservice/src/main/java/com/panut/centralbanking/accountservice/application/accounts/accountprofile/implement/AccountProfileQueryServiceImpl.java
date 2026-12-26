package com.panut.centralbanking.accountservice.application.accounts.accountprofile.implement;

import com.panut.centralbanking.accountservice.api.request.GetAccountIdWithOwnershipRequest;
import com.panut.centralbanking.accountservice.api.request.serviceonly.GetAccountIdFromNumbersRequest;
import com.panut.centralbanking.accountservice.api.response.serviceonly.AccountPaymentResponse;
import com.panut.centralbanking.accountservice.application.accounts.accountprofile.service.AccountProfileQueryService;
import com.panut.centralbanking.accountservice.infrastructure.repository.AccountProfileRepository;
import com.panut.centralbanking.appcore.exceptions.NotFound;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Map;

@Slf4j
@Service
public class AccountProfileQueryServiceImpl implements AccountProfileQueryService {
    private final AccountProfileRepository accountProfileRepository;

    public AccountProfileQueryServiceImpl(AccountProfileRepository accountProfileRepository) {
        this.accountProfileRepository = accountProfileRepository;
    }


    @Override
    public Mono<AccountPaymentResponse> getAccountIdsFromNumber(
            final GetAccountIdFromNumbersRequest r,
            final GetAccountIdWithOwnershipRequest rOwnership) {
        return accountProfileRepository.getIdsFromAccountNumbers(r.getAccountNumbers())
                .collectMap(ap -> ap.getAccountNumber(),
                        ap -> ap.getId())
                .map(map -> {
                    var rSize = r.getAccountNumbers().size();

                    if (map.size() != rSize)
                        throw new NotFound("Account ids from account numbers, size " +
                                "mismatched, current is " + map.size() + " but " +
                                "expecting " + rSize);

                    return map;
                })
                .flatMap(map -> accountProfileRepository
                        .getPrincipalId(rOwnership.getPrincipalCustomerId(),
                                rOwnership.getAccountNumber())
                        .map(ownershipQueryResult -> {

                            map.put(rOwnership.getAccountNumber(),
                                    ownershipQueryResult.getId());

                            return new AccountPaymentResponse(map,
                                    ownershipQueryResult.getBalance());
                        })
                )
                .switchIfEmpty(Mono.error(
                        () -> new NotFound("Account ids from account numbers not found.")
                ))
                .doOnSuccess(a ->
                        log.info("Successfully get account ids from numbers and principal for" +
                                "payment transfer via account numbers."))
                .doOnError(err ->
                        log.error("Failed to get account ids from numbers, {}",
                                err.getLocalizedMessage()));
    }
}
