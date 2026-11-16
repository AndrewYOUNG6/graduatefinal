package com.stylelab.auth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
@Service
public class AdminSessionService {
    private record Session(String username,long expiresAt) {}
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    @Value("${stylelab.admin.username:admin}") private String username;
    @Value("${stylelab.admin.password:stylelab123}") private String password;
    public String login(String inputUser, String inputPassword) { if (!username.equals(inputUser) || !password.equals(inputPassword)) return null; String token = UUID.randomUUID().toString(); sessions.put(token, new Session(inputUser,Instant.now().plusSeconds(28800).getEpochSecond())); return token; }
    public String resolve(String token) { Session session=token==null?null:sessions.get(token);if(session==null||session.expiresAt()<Instant.now().getEpochSecond()){if(token!=null)sessions.remove(token);return null;}return session.username(); }
    public boolean valid(String token) { return resolve(token)!=null; }
    public void logout(String token) { if (token != null) sessions.remove(token); }
}
