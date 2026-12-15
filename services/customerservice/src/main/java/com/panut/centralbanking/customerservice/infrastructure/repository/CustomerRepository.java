package com.panut.centralbanking.customerservice.infrastructure.repository;

import com.panut.centralbanking.customerservice.infrastructure.model.Customer;
import com.panut.centralbanking.customerservice.infrastructure.repository.queryresult.CustomerWithCustomerProfile;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface CustomerRepository extends ReactiveCrudRepository
<Customer, String> {

    @Query("""
            SELECT c.id FROM customers c
            WHERE c.id = :id
            """)
    Mono<String> findIdById(@Param("id") String id);

    @Query("""
            SELECT c.user_id FROM customers c
            WHERE c.id = :id
            """)
    Mono<String> findUserIdFromId(@Param("id") String id);

    @Query("""
            SELECT c.id FROM customers c
            WHERE c.user_id = :userId
            """)
    Mono<String> findIdFromUserId(@Param("userId") String userId);


}
