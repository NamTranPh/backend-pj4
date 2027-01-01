package com.example.backend_pj4.common.exceptions;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.SQLException;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

import com.example.backend_pj4.common.constants.ErrorCode;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void activeEpisodeNumberConflictReturnsSpecificConflictCode() {
        var cause = new ConstraintViolationException(
                "duplicate active episode number",
                new SQLException("duplicate key"),
                "uk_episode_movie_active_number");

        var response = handler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("could not execute statement", cause));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(ErrorCode.EPISODE_NUMBER_ALREADY_EXISTS.name().toLowerCase(),
                response.getBody().getCode());
    }

    @Test
    void unrelatedConstraintConflictDoesNotLookLikeEpisodeNumberConflict() {
        var cause = new ConstraintViolationException(
                "duplicate email",
                new SQLException("duplicate key"),
                "uk_users_email");

        var response = handler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("could not execute statement", cause));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(ErrorCode.INTERNAL_SERVER_ERROR.name().toLowerCase(),
                response.getBody().getCode());
    }
}
