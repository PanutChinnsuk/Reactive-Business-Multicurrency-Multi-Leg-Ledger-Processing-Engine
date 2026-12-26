package com.panut.centralbanking.accountservice.infrastructure.repository;

import com.panut.centralbanking.accountservice.infrastructure.model.AccountProfile;
import com.panut.centralbanking.accountservice.infrastructure.repository.queryresult.PaymentOwnershipQueryResult;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface AccountProfileRepository
        extends ReactiveCrudRepository<AccountProfile, String> {


    @Query("""
            SELECT ap.id, ap.account_number FROM account_profiles ap
            WHERE ap.account_number IN (:accountNumbers)
            """)
    Flux<AccountProfile> getIdsFromAccountNumbers(@Param("accountNumbers")
                                                  Collection<String> accountNumbers);

    @Query("""
            SELECT ap.id, ab.balance FROM account_profiles ap
            JOIN accounts a ON
            a.customer_id = :currentCustomerId AND
            a.id = ap.id
            JOIN account_balances ab ON
            ab.id = ap.id
            WHERE ap.account_number = :principalAccountNumber
            """)
    Mono<PaymentOwnershipQueryResult> getPrincipalId(@Param("currentCustomerId") String currentCustomerId,
                                                     @Param("principalAccountNumber") String principalAccountNumber);
}
