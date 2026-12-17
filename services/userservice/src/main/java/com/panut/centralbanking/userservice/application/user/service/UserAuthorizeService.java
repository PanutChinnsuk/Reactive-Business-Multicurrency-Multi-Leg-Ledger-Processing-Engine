package com.panut.centralbanking.userservice.application.user.service;

import com.panut.centralbanking.userservice.api.request.UserAuthorizeRequest;
import com.panut.centralbanking.userservice.api.response.UserAuthorizedResponse;
import com.panut.centralbanking.userservice.api.response.UserCreatedData;
import reactor.core.publisher.Mono;

public interface UserAuthorizeService {
    Mono<UserAuthorizedResponse> attemptAuthorize(UserAuthorizeRequest r);
}
