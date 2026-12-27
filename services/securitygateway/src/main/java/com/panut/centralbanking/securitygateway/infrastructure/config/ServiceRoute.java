package com.panut.centralbanking.securitygateway.infrastructure.config;

import com.panut.centralbanking.securitygateway.infrastructure.security.filters.filter.AnonymousFilter;
import com.panut.centralbanking.securitygateway.infrastructure.security.filters.filter.AuthorizedFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceRoute {
    private final AnonymousFilter anonymousFilter;
    private final AuthorizedFilter authorizedFilter;

    public ServiceRoute(AnonymousFilter anonymousFilter, AuthorizedFilter authorizedFilter) {
        this.anonymousFilter = anonymousFilter;
        this.authorizedFilter = authorizedFilter;
    }


    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("AUTHENTICATIONSERVICE", a ->
                        a.path("/authentication/**")
                                .filters(f -> f.filter(anonymousFilter))
                                .uri("lb://AUTHENTICATIONSERVICE")
                )
                .build();
    }
}
