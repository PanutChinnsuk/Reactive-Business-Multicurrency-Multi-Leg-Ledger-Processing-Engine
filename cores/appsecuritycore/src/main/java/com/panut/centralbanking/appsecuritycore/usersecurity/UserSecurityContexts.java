package com.panut.centralbanking.appsecuritycore.usersecurity;

import com.panut.centralbanking.appcore.exceptions.Unauthorized;
import com.panut.centralbanking.appsecuritycore.usersecurity.context.UserPrincipal;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import reactor.core.publisher.Mono;

public class UserSecurityContexts {



    public static Mono<UserPrincipal> getCurrentUser() {
        return ReactiveSecurityContextHolder.getContext()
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
}
