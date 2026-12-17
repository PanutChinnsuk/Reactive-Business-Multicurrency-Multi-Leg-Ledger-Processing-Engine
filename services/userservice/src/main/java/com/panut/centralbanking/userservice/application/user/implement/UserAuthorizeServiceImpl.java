package com.panut.centralbanking.userservice.application.user.implement;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appsecuritycore.encoder.BCrypts;
import com.panut.centralbanking.userservice.api.request.UserAuthorizeRequest;
import com.panut.centralbanking.userservice.api.response.UserAuthorizedResponse;
import com.panut.centralbanking.userservice.application.user.service.UserAuthorizeService;
import com.panut.centralbanking.userservice.infrastructure.model.UserCredentialProfile;
import com.panut.centralbanking.userservice.infrastructure.repository.UserCredentialProfileRepository;
import com.panut.centralbanking.userservice.infrastructure.repository.UserRoleListElementRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class UserAuthorizeServiceImpl implements UserAuthorizeService {
    private final UserCredentialProfileRepository repository;
    private final UserRoleListElementRepository userRoleListElementRepository;
    private final BCrypts bCrypts;

    public UserAuthorizeServiceImpl(UserCredentialProfileRepository repository,
                                    UserRoleListElementRepository userRoleListElementRepository,
                                    BCrypts bCrypts) {
        this.repository = repository;
        this.userRoleListElementRepository = userRoleListElementRepository;
        this.bCrypts = bCrypts;
    }

    private <T> Mono<T> error() {
        return Mono.error(
                () -> new BusinessException("Invalid credential.")
        );
    }

    private Mono<UserCredentialProfile> defaultCredential(final UserAuthorizeRequest r) {
        return repository.findByUsername(r.getUsername())
                .flatMap(credential -> bCrypts
                        .matched(r.getPassword(),
                                credential.getPasswordHash())
                        .flatMap(matched -> {
                            log.info("Credential matched? {}", matched);

                            if (!matched)
                                return error();

                            return Mono.just(credential);
                        })
                );


    }

    @Override
    public Mono<UserAuthorizedResponse> attemptAuthorize(final UserAuthorizeRequest r) {
        return defaultCredential(r)
                .flatMap(credential ->
                        userRoleListElementRepository.findRolesFromUserId(credential.getId())
                                .collectList()
                                .map(roles ->
                                        new UserAuthorizedResponse(
                                                credential.getId(),
                                                r.getUsername(),
                                                roles
                                        ))
                )
                .switchIfEmpty(error())
                .doOnSuccess(a ->
                        log.info("Successfully login."))
                .doOnError(err ->
                        log.error("Failed to login, {}", err.getLocalizedMessage()));


    }
}

