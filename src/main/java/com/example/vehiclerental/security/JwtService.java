package com.example.vehiclerental.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.example.vehiclerental.user.UserRepository;

@Service
public class JwtService {
    private final SecretKey key;
    private final long minutes;
    private final UserRepository users;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.minutes}") long minutes, UserRepository users) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.minutes = minutes;
        this.users = users;
    }

    public String generateToken(String email) {
        var user = users.findByEmail(email).orElseThrow();
        return Jwts.builder().subject(email).claim("role", user.getRole().name())
                .issuedAt(new Date())
                .expiration(Date.from(Instant.now().plus(Duration.ofMinutes(minutes))))
                .signWith(key).compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}
