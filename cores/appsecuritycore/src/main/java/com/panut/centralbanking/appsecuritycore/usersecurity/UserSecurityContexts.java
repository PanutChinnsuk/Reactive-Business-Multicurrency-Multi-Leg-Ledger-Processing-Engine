package com.panut.centralbanking.appsecuritycore.usersecurity;

import com.panut.centralbanking.appcore.exceptions.Unauthorized;
import com.panut.centralbanking.appsecuritycore.usersecurity.context.UserPrincipal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import reactor.core.publisher.Mono;

import java.util.Collections;

@Slf4j
public class UserSecurityContexts {



    public static Mono<UserPrincipal> getCurrentUser() {
        return ReactiveSecurityContextHolder.getContext()
                .switchIfEmpty(
                      Mono.error(
                              () -> new Unauthorized("Security Context is empty.")
                      )
                )
                .map(ctx -> {
                    var auth = ctx.getAuthentication();

                    if (auth == null || !auth.isAuthenticated())
                        throw new Unauthorized("Unauthorized user.");

                    var principal = auth.getPrincipal();

                    if (principal == null ||
                            !(principal instanceof UserPrincipal))
                        throw new Unauthorized("Unauthorized principal.");

                    return (UserPrincipal) principal;
                });
    }

    public static Mono<UserPrincipal> getPossibleCurrentUser() {
        return getCurrentUser()
                .onErrorResume(err -> {
                    log.info("resume getPossibleCurrentUser");
                    return Mono.just(UserPrincipal.undefinedPrincipal());
                });
    }
}
