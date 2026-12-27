package com.example.vehiclerental.auth;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RefreshTokenService {
    private final RefreshTokenRepository repo;

    public RefreshTokenService(RefreshTokenRepository repo) { this.repo = repo; }

    @Transactional
    public String issue(String email) {
        String token = UUID.randomUUID().toString();
        repo.save(new RefreshToken(hash(token), email, Instant.now().plus(Duration.ofDays(7))));
        return token;
    }

    @Transactional
    public String consume(String token) {
        RefreshToken t = repo.findByTokenHash(hash(token)).orElseThrow(this::invalid);
        if (repo.consume(t.getId()) == 0 || t.getExpiresAt().isBefore(Instant.now())) throw invalid();
        return t.getUserEmail();
    }

    @Transactional
    public void revoke(String token) {
        repo.findByTokenHash(hash(token)).ifPresent(t -> repo.consume(t.getId()));
    }

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in again");
    }

    private String hash(String token) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
