package com.panut.centralbanking.securitygateway.infrastructure.security.filters;

import com.panut.centralbanking.appsecuritycore.signature.WebHeaders;
import com.panut.centralbanking.appsecuritycore.signature.secretkeys.HMACs;
import com.panut.centralbanking.securitygateway.infrastructure.property.SecurityCoreProperty;
import com.panut.centralbanking.securitygateway.infrastructure.security.filters.headerwrapper.Forwarded;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class ServerWebExchangeService {
    private final SecurityCoreProperty property;

    public ServerWebExchangeService(SecurityCoreProperty property) {
        this.property = property;
    }

    public Mono<Forwarded> getForwarded(final ServerWebExchange exchange) {
        return Mono.defer(() -> {
            var request = exchange.getRequest();
            var path = request.getPath().contextPath()
                    .value();
            var xffIp = request.getHeaders()
                    .getFirst("X-Forwarded-For");

            var ip = xffIp != null && !xffIp.isEmpty()
                    ? xffIp
                    : request.getRemoteAddress()
                    .getAddress()
                    .getHostAddress();

            return Mono.just(new Forwarded(ip, path, null));
        });
    }


    public Mono<Forwarded> getForwardedWithUser(final ServerWebExchange exchange) {
        return getForwarded(exchange)
                .flatMap(forwarded -> {
                    return WebHeaders.getUserPrincipal(exchange,
                            HMACs.stringToSecretKey(property.getApiKey()))
                            .map(user -> forwarded.possibleUserPrincipal(user));
                });

    }
}
