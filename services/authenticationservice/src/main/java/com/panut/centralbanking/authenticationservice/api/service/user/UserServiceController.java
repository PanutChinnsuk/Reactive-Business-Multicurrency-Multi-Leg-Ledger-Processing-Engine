package com.panut.centralbanking.authenticationservice.api.service.user;

import com.panut.centralbanking.appcore.client.Retrieves;
import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.servicemaps.map.UserService;
import com.panut.centralbanking.authenticationservice.api.service.user.request.UserAuthorizeRequest;
import com.panut.centralbanking.authenticationservice.api.service.user.response.UserAuthorizedResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class UserServiceController {
    private final WebClient userServiceWebClient;

    public UserServiceController(WebClient userServiceWebClient) {
        this.userServiceWebClient = userServiceWebClient;
    }



    public Mono<UserAuthorizedResponse> attemptAuthorize(
            final UserAuthorizeRequest r) {
        return Retrieves
                .doRequest(userServiceWebClient,
                        UserService.AUTHORIZE_FULL_PATH,
                        r,
                        BusinessException.class,
                        "attemptAuthorize",
                        UserAuthorizedResponse.class);
    }
}
