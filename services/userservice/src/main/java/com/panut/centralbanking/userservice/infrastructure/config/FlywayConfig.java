package com.panut.centralbanking.userservice.infrastructure.config;

import org.flywaydb.core.Flyway;
import org.springframework.boot.r2dbc.autoconfigure.R2dbcProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {


    @Bean(initMethod = "migrate")
    public Flyway flyway(R2dbcProperties prop) {
        return Flyway.configure()
                .dataSource(prop.getUrl()
                        .replace("r2dbc", "jdbc"),
                        prop.getUsername(),
                        prop.getPassword())
                .batch(true)
                .baselineOnMigrate(true)
                .table("user_service_flyway_history")
                .load();
    }
}
