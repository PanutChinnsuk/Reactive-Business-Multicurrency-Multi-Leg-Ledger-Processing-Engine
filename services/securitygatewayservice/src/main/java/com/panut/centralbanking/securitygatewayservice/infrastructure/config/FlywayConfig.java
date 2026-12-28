package com.panut.centralbanking.securitygatewayservice.infrastructure.config;

import com.panut.centralbanking.appR2dbccore.flyway.DefaultFlywayBuilder;
import org.flywaydb.core.Flyway;
import org.springframework.boot.r2dbc.autoconfigure.R2dbcProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {


    @Bean
    public Flyway flyway(R2dbcProperties prop) {
        return DefaultFlywayBuilder
                .defaultFlywayMigrated(prop,
                        "gateway_service_flyway_history");
    }
}
