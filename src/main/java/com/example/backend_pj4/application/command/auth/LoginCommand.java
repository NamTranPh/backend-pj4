package com.example.backend_pj4.application.command.auth;

public record LoginCommand(String email, String password, String userAgent, String ipAddress) {}
