package com.example.backend_pj4.application.port.out;

public interface AccountStatusEmailSender {
    void sendStatusChanged(String email, String displayName, boolean banned);
}
