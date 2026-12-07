package com.example.backend_pj4.application.port.out;

public interface PlaybackTokenService {

    String issueToken(String contentId, String contentType, String userId, String masterPlaylistKey);

    String issueRevision(String contentId, String type, String masterKey);
    String resolveRevision(String contentId, String type, String revision);

    PlaybackTokenPayload verifyToken(String token);

    record PlaybackTokenPayload(String contentId, String contentType, String userId, String masterPlaylistKey) {}
}
