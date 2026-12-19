package com.panut.centralbanking.accountservice.application.accounts.accountoverdraft.implement;

import com.panut.centralbanking.accountservice.api.request.serviceonly.OverdraftLookupRequest;
import com.panut.centralbanking.accountservice.api.response.serviceonly.OverdraftLookupResponse;
import com.panut.centralbanking.accountservice.application.accounts.accountoverdraft.service.AccountOverdraftLookupService;
import com.panut.centralbanking.accountservice.core.AccountOverdraftStatus;
import com.panut.centralbanking.accountservice.infrastructure.model.AccountOverdraft;
import com.panut.centralbanking.accountservice.infrastructure.repository.AccountBalanceRepository;
import com.panut.centralbanking.accountservice.infrastructure.repository.AccountOverdraftRepository;
import com.panut.centralbanking.accountservice.infrastructure.repository.AccountRepository;
import com.panut.centralbanking.appcore.exceptions.NotFound;
import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class AccountOverdraftLookupServiceImpl implements AccountOverdraftLookupService {
    private final AccountOverdraftRepository accountOverdraftRepository;
    private final AccountRepository accountRepository;
    private final AccountBalanceRepository accountBalanceRepository;

    public AccountOverdraftLookupServiceImpl(AccountOverdraftRepository accountOverdraftRepository,
                                             AccountRepository accountRepository,
                                             AccountBalanceRepository accountBalanceRepository) {
        this.accountOverdraftRepository = accountOverdraftRepository;
        this.accountRepository = accountRepository;
        this.accountBalanceRepository = accountBalanceRepository;
    }


    @Override
    public Mono<OverdraftLookupResponse> lookup(final OverdraftLookupRequest r) {
        return Mono.defer(() -> {
            if (r.hasOverdraftedIds()) {
                log.info("has overdrafted id");
                return withOverdraftedIds(r);
            }
            log.info("does not have overdrafted id");

            return withNoOverdraftedIds(r);

        }).doOnSuccess(a ->
                log.info("Successfully lookup."))
          .doOnError(err ->
                        log.error("Failed to lookup, {}", err.getLocalizedMessage()));
    }

    private Mono<OverdraftLookupResponse> withNoOverdraftedIds(
            final OverdraftLookupRequest r) {
        return accountOverdraftRepository.stillUnpaid(
                r.getCurrentCustomerId(),
                r.getCurrentAccountId(),
                AccountOverdraftStatus.UNPAID)
                .flatMap(unpaid ->
                        Mono.<OverdraftLookupResponse>error(
                                () -> new SystemMisused("To pay account's overdraft that " +
                                        "does not have a body, required all overdrafts with body " +
                                        "to be paid first.")
                        )
                )
                .switchIfEmpty(getEmpty(r));

    }

    private Mono<OverdraftLookupResponse> withOverdraftedIds(
            final OverdraftLookupRequest r) {
        return accountOverdraftRepository.lookupWithIds(
                r.getOverdraftedIds(),
                        r.getCurrentCustomerId(),
                        r.getCurrentAccountId())
                .collectList()
                .map(list -> {
                    if (list.size() != r.getOverdraftedIds().size())
                        throw new NotFound("AccountOverdrafted ids size mismatched.");

                    var totalRequiredPay = BigDecimal.ZERO;
                    var first = list.getFirst();
                    var firstTransactionId = first.getTransactionId();
                    var firstTransactionLineId = first.getTransactionLineId();

                    log.info("firstTransactionId, {}", firstTransactionId);
                    log.info("firstTransactionLineId, {}", firstTransactionLineId);

                    for (int i = 1; i < list.size(); i++) {
                        var next = list.get(i);
                        var nextTransactionId = next.getTransactionId();
                        var nextTransactionLineId = next.getTransactionLineId();

                        log.info("nextTransactionId, {}", nextTransactionId);
                        log.info("nextTransactionLineId, {}", nextTransactionLineId);

                        if (!compare(firstTransactionId, nextTransactionId))
                            throw new SystemMisused("Overdrafted accounts from overdraftedIds " +
                                    "required all to have the same transaction id.");

                        if (!compare(firstTransactionLineId, nextTransactionLineId))
                            throw new SystemMisused("Overdrafted accounts from overdraftedIds " +
                                    "required all to have the same transaction line id.");

                        totalRequiredPay = getTotalRequiredPay(next, totalRequiredPay);
                    }
                    totalRequiredPay = getTotalRequiredPay(first, totalRequiredPay);

                    log.info("totalRequiredPay, {}", totalRequiredPay);

                    var response = new OverdraftLookupResponse(r.getOverdraftedIds(),
                            firstTransactionId,
                            firstTransactionLineId);
                    response.addTotalRequiredPay(totalRequiredPay);

                    return response;
                })
                .switchIfEmpty(
                        Mono.error(
                                () -> new NotFound("Can't lookup to overdrafted accounts with " +
                                        "transaction id, does not exists within.")
                        )
                );
    }

    private BigDecimal getTotalRequiredPay(final AccountOverdraft accountOverdraft,
                                           final BigDecimal totalRequiredPay) {
        return totalRequiredPay.add(accountOverdraft.getAmount()
                .subtract(accountOverdraft.getPaid()));
    }

    private boolean compare(String of, String to) {
        if (of == null)
            return to == null;

        return of.equals(to);
    }

    private Mono<OverdraftLookupResponse> getEmpty(final OverdraftLookupRequest r) {
        return accountBalanceRepository.justOverdrafted(
                        r.getCurrentCustomerId(),
                        r.getCurrentAccountId())
                .map(amount -> {
                    var response = new OverdraftLookupResponse();
                    response.addTotalRequiredPay(amount);

                    return response;
                });
    }

}
