package com.panut.centralbanking.paymentservice.infrastructure.config;

import org.flywaydb.core.Flyway;
import org.springframework.boot.r2dbc.autoconfigure.R2dbcProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {


    @Bean
    public Flyway flyway(R2dbcProperties r2dbcProperties) {
        Flyway flyway = Flyway.configure()
                .dataSource(
                        r2dbcProperties.getUrl().replace(
                                "r2dbc", "jdbc"
                        ),
                        r2dbcProperties.getUsername(),
                        r2dbcProperties.getPassword()
                ).baselineOnMigrate(true)
                .batch(true)
                .table("payment_service_flyway_history")
                .load();

        flyway.migrate();
        return flyway;
    }
}
