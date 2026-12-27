package com.example.vehiclerental.auth;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String tokenHash;
    private String userEmail;
    private Instant expiresAt;

    protected RefreshToken() {}

    public RefreshToken(String tokenHash, String userEmail, Instant expiresAt) {
        this.tokenHash = tokenHash;
        this.userEmail = userEmail;
        this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public Instant getExpiresAt() { return expiresAt; }
}
