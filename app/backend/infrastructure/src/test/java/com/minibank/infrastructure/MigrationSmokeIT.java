package com.minibank.infrastructure;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies all Flyway migrations apply cleanly against PostgreSQL 15
 * and produce the expected tables.
 */
class MigrationSmokeIT extends AbstractPostgresIT {

    @Test
    void allMigrationsApplyAndCreateExpectedTables() throws Exception {
        Flyway flyway = Flyway.configure()
            .dataSource(jdbcUrl(), username(), password())
            .locations("classpath:db/migration")
            .cleanDisabled(false)
            .load();
        flyway.clean();
        flyway.migrate();

        Set<String> tables = new HashSet<>();
        try (Connection cn = DriverManager.getConnection(jdbcUrl(), username(), password());
             ResultSet rs = cn.getMetaData().getTables(null, "public", null, new String[]{"TABLE"})) {
            while (rs.next()) {
                tables.add(rs.getString("TABLE_NAME"));
            }
        }

        assertThat(tables)
            .as("schema tables present after all migrations")
            .contains("users", "accounts", "transactions", "idempotency_log", "refresh_tokens", "audit_log");
    }
}
