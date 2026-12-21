package com.panut.centralbanking.securitygatewayservice.infrastructure.config;

import org.flywaydb.core.Flyway;
import org.springframework.boot.r2dbc.autoconfigure.R2dbcProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {


    @Bean
    public Flyway flyway(R2dbcProperties prop) {
        Flyway flyway = Flyway.configure()
                .dataSource(prop.getUrl()
                        .replace("r2dbc", "jdbc"),
                        prop.getUsername(),
                        prop.getPassword())
                .batch(true)
                .baselineOnMigrate(true)
                .table("gateway_service_flyway_history")
                .load();

        flyway.migrate();
        return flyway;
    }
}
