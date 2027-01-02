package com.panut.centralbanking.appsecuritycore.signature;

import com.panut.centralbanking.appsecuritycore.signature.body.CoreHeadersBody;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;

@Slf4j
public class CoreHeaders {
    public static final String USER_AUTHORIZATION_HEADER = "Authorization";
    public static final String USER_REFRESH_AUTHORIZATION_HEADER = "RefreshAuthorization";
    public static final String SERVICE_AUTHORIZATION_HEADER = "ServiceAuthorization";




    public static final Mono<CoreHeadersBody> hasHeader(ServerWebExchange ex,
                                                        String expectedHeader,
                                                        String... userRelatedHeaders) {
        return Mono.fromCallable(() -> {
            HttpHeaders httpHeaders = ex.getRequest().getHeaders();
            boolean userCallRequest = userRelatedHeaders.length <= 0
                    ? true
                    : Arrays.stream(userRelatedHeaders)
                    .anyMatch(related -> httpHeaders
                            .containsHeader(related));
            log.debug("is userCallRequest: {}", userCallRequest);

            return new CoreHeadersBody(httpHeaders.containsHeader(expectedHeader),
                    userCallRequest,
                    httpHeaders.getFirst(expectedHeader));
        });
    }

    public static final Mono<String> getExistTokenFromHeader(CoreHeadersBody coreHeadersBody) {
        return Mono.defer(() -> {
            return Mono.just(coreHeadersBody)
                    .map(body -> body.getExpectedHeader())
                    .filter(possibleToken -> possibleToken != null
                            && !possibleToken.isBlank()
                            && possibleToken.startsWith(CorePrefixes.AUTHORIZATION_TOKEN_PREFIXED))
                    .switchIfEmpty(headerError("Header does not started with: "
                            + CorePrefixes.AUTHORIZATION_TOKEN_PREFIXED))

                    .flatMap(fromHeader -> {
                        var sub = fromHeader.substring(
                                CorePrefixes.AUTHORIZATION_TOKEN_PREFIXED.length()
                        );

                        if (sub == null || sub.isBlank())
                            return headerError("Authorization header exists but result " +
                                    "after substring AUTHORIZATION_TOKEN_PREFIXED is null or empty.");

                        return Mono.just(sub);
                    })
                    .switchIfEmpty(headerError("Expecting token after substring " +
                            "authirization token prefixed is empty."));

        });

    }


    private static  <T> Mono<T> headerError(String logMsg) {
        return Mono.error(() -> {
            log.error(logMsg);

            return new IllegalStateException(
                    "Session not found.");
        });
    }

}
