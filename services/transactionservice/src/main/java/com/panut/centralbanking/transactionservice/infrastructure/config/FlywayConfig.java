package com.panut.centralbanking.transactionservice.infrastructure.config;

import com.panut.centralbanking.appR2dbccore.flyway.DefaultFlywayBuilder;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.springframework.boot.r2dbc.autoconfigure.R2dbcProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.init.DataSourceInitializer;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Configuration
public class FlywayConfig {



    @Bean
    public Flyway flyway(R2dbcProperties prop) {
        return DefaultFlywayBuilder
                .defaultFlywayMigrated(prop,
                        "transaction_service_flyway_history");
    }
}
