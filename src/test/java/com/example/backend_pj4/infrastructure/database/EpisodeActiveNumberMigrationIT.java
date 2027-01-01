package com.example.backend_pj4.infrastructure.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.jpa.repository.Query;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import com.example.backend_pj4.infrastructure.database.repositories.MovieJpaRepository;
import com.example.backend_pj4.infrastructure.database.repositories.EpisodeJpaRepository;

/** Exercises the Flyway DDL against a session-local table on the configured MySQL test database. */
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=none")
class EpisodeActiveNumberMigrationIT {

    @Autowired
    private DataSource dataSource;

    @Test
    void deletedEpisodeReleasesNumberAndMovieRestoreLeavesItDeleted() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            try {
                statement.execute("""
                    CREATE TEMPORARY TABLE episode (
                        id VARCHAR(36) NOT NULL,
                        movie_id VARCHAR(36) NOT NULL,
                        episode_number INT NOT NULL,
                        deleted_at DATETIME(6) NULL,
                        PRIMARY KEY (id),
                        UNIQUE KEY UK5epowkwep8ibm977ebqjf2l5k (movie_id, episode_number)
                    ) ENGINE=InnoDB
                    """);
                statement.execute("""
                    INSERT INTO episode (id, movie_id, episode_number, deleted_at)
                    VALUES ('deleted-old', 'movie-1', 2, CURRENT_TIMESTAMP(6))
                    """);

                ScriptUtils.executeSqlScript(connection,
                        new ClassPathResource("db/migration/V4__unique_active_episode_number.sql"));

                statement.execute("""
                    INSERT INTO episode (id, movie_id, episode_number)
                    VALUES ('active-new', 'movie-1', 2)
                    """);
                assertThrows(SQLException.class, () -> statement.execute("""
                    INSERT INTO episode (id, movie_id, episode_number)
                    VALUES ('active-duplicate', 'movie-1', 2)
                    """));

                statement.executeUpdate(repositoryQuery("softDeleteEpisodesByMovieId"));
                statement.executeUpdate(repositoryQuery("restoreEpisodesByMovieId"));

                try (var result = statement.executeQuery("""
                    SELECT id, deleted_at IS NULL AS active
                    FROM episode
                    WHERE movie_id = 'movie-1' AND episode_number = 2
                    ORDER BY deleted_at IS NULL, id
                    """)) {
                result.next();
                assertEquals("deleted-old", result.getString("id"));
                assertEquals(false, result.getBoolean("active"));
                result.next();
                assertEquals("active-new", result.getString("id"));
                assertEquals(true, result.getBoolean("active"));
                assertEquals(false, result.next());
                }

                String deleteOne = Arrays.stream(EpisodeJpaRepository.class.getDeclaredMethods())
                        .filter(candidate -> candidate.getName().equals("softDeleteByIdAndMovieId"))
                        .findFirst().orElseThrow().getAnnotation(Query.class).value()
                        .replace(":movieId", "'movie-1'").replace(":id", "'active-new'");
                assertEquals(1, statement.executeUpdate(deleteOne));
                try (var result = statement.executeQuery(
                        "SELECT deleted_at IS NOT NULL FROM episode WHERE id = 'active-new'")) {
                    result.next();
                    assertEquals(true, result.getBoolean(1));
                }
            } finally {
                statement.execute("DROP TEMPORARY TABLE IF EXISTS episode");
            }
        }
    }

    private static String repositoryQuery(String methodName) {
        var method = Arrays.stream(MovieJpaRepository.class.getDeclaredMethods())
                .filter(candidate -> candidate.getName().equals(methodName))
                .findFirst()
                .orElseThrow();
        return method.getAnnotation(Query.class).value().replace(":movieId", "'movie-1'");
    }
}
