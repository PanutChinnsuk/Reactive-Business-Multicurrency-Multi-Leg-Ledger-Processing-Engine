package com.panut.centralbanking.appR2dbccore.flyway;

import org.flywaydb.core.Flyway;
import org.springframework.boot.r2dbc.autoconfigure.R2dbcProperties;

public class DefaultFlywayBuilder {


    public static Flyway defaultFlyway(R2dbcProperties r2dbcProperties,
                                       String table) {
        Flyway flyway = Flyway.configure()
                .dataSource(r2dbcProperties.getUrl()
                        .replace("r2dbc", "jdbc"),
                        r2dbcProperties.getUsername(),
                        r2dbcProperties.getPassword())
                .table(table)
                .batch(true)
                .baselineOnMigrate(true)
                .baselineVersion("0")
                .load();

        return flyway;
    }


    public static Flyway defaultFlywayMigrated(R2dbcProperties r2dbcProperties,
                                       String table) {
        Flyway flyway = defaultFlyway(r2dbcProperties, table);
        flyway.migrate();

        return flyway;
    }
}
