package com.example.backend_pj4.infrastructure.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=none")
class RefundAndViewsMigrationIT {
    @Autowired DataSource dataSource;

    @Test void refundMigrationBackfillsPlanAndAddsBankColumns() throws Exception {
        try (Connection connection = dataSource.getConnection(); Statement sql = connection.createStatement()) {
            sql.execute("CREATE TEMPORARY TABLE payment_order (id VARCHAR(36) PRIMARY KEY, plan_name VARCHAR(100))");
            sql.execute("CREATE TEMPORARY TABLE payment_refund (id VARCHAR(36) PRIMARY KEY, payment_order_id VARCHAR(36))");
            sql.execute("INSERT INTO payment_order VALUES ('order', 'VIP')");
            sql.execute("INSERT INTO payment_refund VALUES ('refund', 'order')");
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("db/migration/V6__refund_full_request_bank_details.sql"));
            try (ResultSet rows = sql.executeQuery("SELECT plan_name, bank_name FROM payment_refund WHERE id = 'refund'")) {
                rows.next();
                assertEquals("VIP", rows.getString("plan_name"));
                assertEquals(null, rows.getString("bank_name"));
            }
        }
    }

    @Test void viewMigrationAddsHistoricalEpisodeSessionsWithoutResettingMovieCount() throws Exception {
        try (Connection connection = dataSource.getConnection(); Statement sql = connection.createStatement()) {
            sql.execute("CREATE TEMPORARY TABLE movie (id VARCHAR(36) PRIMARY KEY, view_count BIGINT)");
            sql.execute("CREATE TEMPORARY TABLE playback_session (id VARCHAR(36) PRIMARY KEY, movie_id VARCHAR(36), episode_id VARCHAR(36), counted_at DATETIME(6))");
            sql.execute("INSERT INTO movie VALUES ('movie', 4)");
            sql.execute("INSERT INTO playback_session VALUES ('s1','movie','episode','2026-12-31 12:00:00'), ('s2','movie',NULL,'2026-12-31 12:00:00')");
            ScriptUtils.executeSqlScript(connection, new ClassPathResource("db/migration/V7__align_view_counts_with_qualified_sessions.sql"));
            try (ResultSet rows = sql.executeQuery("SELECT view_count FROM movie WHERE id = 'movie'")) {
                rows.next();
                assertEquals(5, rows.getLong(1));
            }
        }
    }
}
