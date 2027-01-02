package com.panut.centralbanking.appsecuritycore.signature;

import com.panut.centralbanking.appcore.exceptions.Unauthorized;
import com.panut.centralbanking.appsecuritycore.signature.jwt.CoreClaims;
import com.panut.centralbanking.appsecuritycore.usersecurity.context.UserPrincipal;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;

@Slf4j
public class WebHeaders {


    public static Mono<UserPrincipal> getUserPrincipal(final ServerWebExchange exchange,
                                                       final SecretKey secretKey) {
        return CoreHeaders.hasHeader(exchange, CoreHeaders.USER_AUTHORIZATION_HEADER)
                .flatMap(body -> {
                    if (!body.headerExists()) {
                        log.debug("getAccessSessionId not found authorization header.");
                        return Mono.<UserPrincipal>error(
                                () -> new Unauthorized("Session not found.")
                        );
                    }

                    return CoreHeaders.getExistTokenFromHeader(body)
                            .doOnNext(a ->
                                    log.info("Successfully get possible token."))
                            .flatMap(possibleToken ->
                                    CoreClaims.toClaims(possibleToken, secretKey))
                            .map(claims -> {
                                log.info("Claims is validated, getting id.");

                                return CoreClaims.claimsToUserPrincipal(claims);
                            })
                            .doOnNext(a ->
                                    log.info("Get claims' id."));
                });
    }





}
