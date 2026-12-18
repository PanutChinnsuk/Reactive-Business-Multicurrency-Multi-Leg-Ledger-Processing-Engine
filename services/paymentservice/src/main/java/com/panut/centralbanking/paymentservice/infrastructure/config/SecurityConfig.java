package com.panut.centralbanking.paymentservice.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableReactiveMethodSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
@EnableReactiveMethodSecurity
public class SecurityConfig {


    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http.securityContextRepository(
                NoOpServerSecurityContextRepository.getInstance())
                .csrf(csrf -> csrf.disable())
                .authorizeExchange(auth ->
                        auth.anyExchange().hasAuthority("USER")
                )
                .formLogin(login -> login.disable())
                .logout(logout -> logout.disable())
                .build();
    }
}
