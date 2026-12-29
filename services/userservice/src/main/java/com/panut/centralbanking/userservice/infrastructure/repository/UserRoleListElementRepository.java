package com.panut.centralbanking.userservice.infrastructure.repository;


import com.panut.centralbanking.userservice.core.UserRoleEnum;
import com.panut.centralbanking.userservice.infrastructure.model.UserRoleListElement;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface UserRoleListElementRepository
        extends ReactiveCrudRepository<UserRoleListElement, String> {

    Mono<Boolean> existsByUserRoleEnum(UserRoleEnum userRoleEnum);

    @Query("""
            SELECT ure.id FROM user_role_list ure
            WHERE ure.role_enum = :userRoleEnum
            """)
    Mono<String> findIdByUserRoleEnum(@Param("userRoleEnum") UserRoleEnum userRoleEnum);

    @Query("""
            SELECT ure.role_enum FROM user_role_list ure
            JOIN user_roles ur ON
            ur.user_id = :userId AND
            ur.user_role_list_element_id = ure.id
            """)
    Flux<String> findRolesFromUserId(@Param("userId") String userId);
}
