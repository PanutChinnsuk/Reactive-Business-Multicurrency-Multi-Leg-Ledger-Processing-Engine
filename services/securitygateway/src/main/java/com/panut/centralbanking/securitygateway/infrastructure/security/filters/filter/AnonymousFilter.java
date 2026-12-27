package com.panut.centralbanking.securitygateway.infrastructure.security.filters.filter;

import com.panut.centralbanking.securitygateway.infrastructure.security.filters.ServerWebExchangeService;
import com.panut.centralbanking.securitygateway.infrastructure.security.filters.filter.components.FilterComponent;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


@Component
public class AnonymousFilter implements GatewayFilter, Ordered {
    private final FilterComponent filterComponent;
    private final ServerWebExchangeService serverWebExchangeService;

    public AnonymousFilter(FilterComponent filterComponent,
                           ServerWebExchangeService serverWebExchangeService) {
        this.filterComponent = filterComponent;
        this.serverWebExchangeService = serverWebExchangeService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return serverWebExchangeService.getForwarded(exchange)
                .flatMap(filterComponent::rateLimiting)
       .then(chain.filter(exchange));
    }

    @Override
    public int getOrder() {
        return -600;
    }
}
