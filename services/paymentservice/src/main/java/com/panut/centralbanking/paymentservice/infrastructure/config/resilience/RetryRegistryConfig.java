package com.panut.centralbanking.paymentservice.infrastructure.config.resilience;

import com.panut.centralbanking.paymentservice.api.service.accountservice.AccountServiceController;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;

@Configuration
public class RetryRegistryConfig {


    @Bean
    public RetryConfig defaultRetry() {
        return RetryConfig.<ClientResponse>custom()
                .maxAttempts(2)
                .waitDuration(Duration.ofSeconds(1))
                .retryOnResult(client -> client
                        .statusCode().is5xxServerError())
                .build();
    }

    @Bean
    public RetryRegistry defaultRetryRegistry(RetryConfig defaultRetry) {
        var registry = RetryRegistry.of(defaultRetry);
        registry.retry(AccountServiceController.registryName);

        return registry;
    }
}
