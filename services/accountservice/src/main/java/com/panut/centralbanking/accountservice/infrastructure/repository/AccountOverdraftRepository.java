package com.panut.centralbanking.accountservice.infrastructure.repository;

import com.panut.centralbanking.accountservice.core.AccountOverdraftStatus;
import com.panut.centralbanking.accountservice.infrastructure.model.AccountOverdraft;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.List;

public interface AccountOverdraftRepository
        extends ReactiveCrudRepository<AccountOverdraft, String> {

    @Query("""
            SELECT od.* FROM account_overdrafts od 
            WHERE od.id = :accountOverdraftId
            FOR UPDATE
            """)
    Mono<AccountOverdraft> findGenericUpdateById(@Param("accountOverdraftId")
                                           String accountOverdraftId);


    @Query("""
            SELECT od.* FROM account_overdrafts od
            WHERE od.id IN (:accountOverdraftIds)
            FOR UPDATE
            """)
    Flux<AccountOverdraft> findForClearing(@Param("accountOverdraftIds")
                                           List<String> accountOverdraftIds);


    @Query("""
            SELECT od.* FROM account_overdrafts od
            JOIN accounts a ON
            a.customer_id = :customerId AND a.id = :accountId AND
            od.account_id = a.id
            WHERE od.id IN (:overdraftedIds)
            """)
    Flux<AccountOverdraft> lookupWithIds(@Param("overdraftedIds") Collection<String> overdraftedIds,
                                         @Param("customerId") String currentCustomerId,
                                         @Param("accountId") String currentAccountId);



    @Query("""
            SELECT od.id FROM account_overdrafts od
            JOIN accounts a ON
            a.customer_id = :customerId AND a.id = :accountId AND
            od.account_id = a.id
            WHERE od.status = :unpaidStatus AND
            a.id = :accountId LIMIT 1
            """)
    Mono<String> stillUnpaid(@Param("customerId") String currentCustomerId,
                             @Param("accountId") String currentAccountId,
                           @Param("unpaidStatus")AccountOverdraftStatus unpaidStatus);
}
