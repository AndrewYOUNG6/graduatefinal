package com.stylelab.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserSessionService {
    private record Session(String userId, long expiresAt) {}
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    @Value("${stylelab.auth.token-hours:168}") private long tokenHours;

    public String issue(String userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        sessions.put(token, new Session(userId, Instant.now().plusSeconds(tokenHours * 3600).getEpochSecond()));
        return token;
    }

    public String resolve(String token) {
        Session session = token == null ? null : sessions.get(token);
        if (session == null) return null;
        if (session.expiresAt() < Instant.now().getEpochSecond()) {
            sessions.remove(token);
            return null;
        }
        return session.userId();
    }

    public long expiresInSeconds() { return tokenHours * 3600; }
}
