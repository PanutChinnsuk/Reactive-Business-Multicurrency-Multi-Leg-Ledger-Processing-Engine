package com.panut.centralbanking.securitygateway.infrastructure.config;

import com.panut.centralbanking.securitygateway.infrastructure.security.filters.filter.AnonymousFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
public class SecurityConfig {
    private final AnonymousFilter anonymousFilter;

    public SecurityConfig(AnonymousFilter anonymousFilter) {
        this.anonymousFilter = anonymousFilter;
    }

    private ServerHttpSecurity defaultSecurity(ServerHttpSecurity http) {
        return http.csrf(csrf -> csrf.disable())
                .formLogin(login -> login.disable())
                .logout(logout -> logout.disable())
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance());
    }

    @Bean
    public SecurityWebFilterChain authentication(ServerHttpSecurity http) {
        return defaultSecurity(http)
                .authorizeExchange(auth -> auth.anyExchange()
                        .permitAll())
                .build();
    }
}
