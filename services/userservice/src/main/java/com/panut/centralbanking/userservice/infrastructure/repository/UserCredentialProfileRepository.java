package com.panut.centralbanking.userservice.infrastructure.repository;


import com.panut.centralbanking.userservice.infrastructure.model.User;
import com.panut.centralbanking.userservice.infrastructure.model.UserCredentialProfile;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UserCredentialProfileRepository
        extends ReactiveCrudRepository<UserCredentialProfile, String> {

    @Query("""
            SELECT uc.id, uc.password_hash FROM user_credential_profiles uc
            JOIN user_profiles up ON
            up.id = uc.id AND
            up.username = :username
            JOIN users u ON
            u.id = up.id AND u.id = uc.id
            """)
    Mono<UserCredentialProfile> findByUsername(@Param("username") String username);
}
