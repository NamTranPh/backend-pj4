package com.example.backend_pj4.application.command.auth;

public record RefreshTokenCommand(String rawRefreshToken, String userAgent, String ipAddress) {}
