package com.example.iamservice.auth.service;

import com.example.iamservice.user.model.UserRole;
import com.example.iamservice.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginSessions {
    private static final Duration LIFETIME = Duration.ofMinutes(30);
    private final SecureRandom random = new SecureRandom();
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final UserRepository users;

    public LoginSessions(UserRepository users) {
        this.users = users;
    }

    public String issue(long userId) {
        Instant now = Instant.now();
        sessions.values().removeIf(session -> !session.expiresAt().isAfter(now));
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(userId, now.plus(LIFETIME)));
        return token;
    }

    public boolean mayDeleteVehicle(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")
                || authorization.length() != 50) {
            return false;
        }
        Session session = sessions.get(authorization.substring(7));
        if (session == null || !session.expiresAt().isAfter(Instant.now())) {
            return false;
        }
        return users.findById(session.userId())
                .filter(user -> Boolean.TRUE.equals(user.getActive()))
                .filter(user -> user.getRole() == UserRole.ADMIN)
                .isPresent();
    }

    private record Session(long userId, Instant expiresAt) {}
}
