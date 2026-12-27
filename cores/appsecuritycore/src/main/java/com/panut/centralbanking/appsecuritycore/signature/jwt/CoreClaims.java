package com.panut.centralbanking.appsecuritycore.signature.jwt;

import com.panut.centralbanking.appcore.exceptions.Unauthorized;
import com.panut.centralbanking.appsecuritycore.signature.secretkeys.HMACs;
import com.panut.centralbanking.appsecuritycore.usersecurity.context.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import javax.crypto.SecretKey;
import java.util.List;

@Slf4j
public class CoreClaims {
    public static final String USER_ID_CLAIM = "userId";
    public static final String CUSTOMER_ID_CLAIM = "customerId";
    public static final String USER_AUTHORITIES_CLAIM = "userAuthorities";
    public static final String USER_NAME_CLAIM = "username";
    public static final String VERSION = "version";

    public static final String SERVICE_AUTHORITIES_CLAIM = "serviceAuthorities";




    public static Mono<Claims> toClaims(String token,
                                        SecretKey secretKey) {
       return Mono.defer(() -> {
           log.debug("CoreClaims toClaims using {}", token);

           return Mono.just(Jwts.parser()
                   .verifyWith(secretKey)
                   .build()
                   .parseSignedClaims(token)
                   .getPayload())
                   .onErrorMap(error -> new Unauthorized(
                           error.getLocalizedMessage()
                   ));
       }).subscribeOn(Schedulers.boundedElastic());
    }

    public static UserPrincipal claimsToUserPrincipal(final Claims validatedClaims) {
        List<String> userAuthorities = CoreClaims
                .getCollection(validatedClaims,
                        CoreClaims.USER_AUTHORITIES_CLAIM);
        String username = CoreClaims
                .getValue(validatedClaims,
                        CoreClaims.USER_NAME_CLAIM);
        String userId = CoreClaims
                .getValue(validatedClaims,
                        CoreClaims.USER_ID_CLAIM);
        String customerId = CoreClaims
                .getValue(validatedClaims,
                        CoreClaims.CUSTOMER_ID_CLAIM);

        Long version = CoreClaims
                .getLongValue(validatedClaims,
                        CoreClaims.VERSION);
        String sessionId = validatedClaims.getId();

        return new UserPrincipal(userAuthorities, username)
                .withUserId(userId)
                .withSessionId(sessionId)
                .withVersion(version)
                .withCustomerId(customerId);
    }


    public static List<String> getCollection(Claims validatedClaims,
                                      String claim) {
        List<String> listOf = validatedClaims.get(claim, List.class);
        if (listOf == null) throwClaimNotFound(claim);

        return listOf;
    }

    public static String getId(Claims validatedClaims) {
        String value = validatedClaims.getId();
        if (value == null) throwClaimNotFound("Id");

        return value;
    }

    public static String getValue(Claims validatedClaims,
                                  String claim) {
        String value = validatedClaims.get(claim, String.class);
        if (value == null) throwClaimNotFound(claim);

        return value;
    }

    public static Long getLongValue(Claims validatedClaims,
                                  String claim) {
        Long value = validatedClaims.get(claim, Long.class);
        if (value == null) throwClaimNotFound(claim);

        return value;
    }

    public static Mono<List<String>> getCollectionMono(Claims validatedClaims,
                                                       String claim) {
        return Mono.fromCallable(() -> getCollection(validatedClaims, claim))
                .subscribeOn(Schedulers.boundedElastic());
    }

    public static Mono<String> getValueMono(Claims validatedClaims,
                                            String claim) {
        return Mono.fromCallable(() -> getValue(validatedClaims, claim))
                .subscribeOn(Schedulers.boundedElastic());
    }


    private static void throwClaimNotFound(String claims) {
        throw new IllegalStateException("Validated claim" +
                " does not contain " + claims + " claims.");
    }
}
