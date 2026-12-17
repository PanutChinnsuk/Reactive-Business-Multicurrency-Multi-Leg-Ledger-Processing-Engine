package com.panut.centralbanking.userservice.testrepository;


import com.panut.centralbanking.userservice.core.UserRoleEnum;
import com.panut.centralbanking.userservice.infrastructure.model.UserRole;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UserRoleTestRepository
        extends ReactiveCrudRepository<UserRole, String> {



    Mono<Void> deleteByUserId(String userId);
}
