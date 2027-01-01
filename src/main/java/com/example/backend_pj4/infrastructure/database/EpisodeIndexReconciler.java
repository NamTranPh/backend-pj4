// Cập nhật database hiện có theo cách dự án đang chạy: khi ddl-auto=update, kiểm tra key mới rồi mới gỡ key cũ.
package com.example.backend_pj4.infrastructure.database;

import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class EpisodeIndexReconciler implements ApplicationRunner {

    private static final String OLD_INDEX = "UK5epowkwep8ibm977ebqjf2l5k";
    private static final String ACTIVE_INDEX = "uk_episode_movie_active_number";

    private final JdbcTemplate jdbcTemplate;
    private final Environment environment;

    @Override
    public void run(org.springframework.boot.ApplicationArguments args) {
        if (!"update".equalsIgnoreCase(environment.getProperty("spring.jpa.hibernate.ddl-auto"))) {
            return;
        }

        boolean oldIndexExists = indexExists(OLD_INDEX);
        if (!oldIndexExists) {
            return;
        }
        if (!indexExists(ACTIVE_INDEX)) {
            throw new IllegalStateException("Active episode number index is missing; old index was kept");
        }

        jdbcTemplate.execute("ALTER TABLE episode DROP INDEX `" + OLD_INDEX + "`");
        log.info("Removed legacy episode number index after Hibernate schema update");
    }

    private boolean indexExists(String indexName) {
        Integer count = jdbcTemplate.queryForObject("""
                SELECT COUNT(*) FROM information_schema.statistics
                WHERE table_schema = DATABASE() AND table_name = 'episode' AND index_name = ?
                """, Integer.class, indexName);
        return count != null && count > 0;
    }
}
