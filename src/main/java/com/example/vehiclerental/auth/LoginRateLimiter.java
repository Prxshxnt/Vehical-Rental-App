package com.example.vehiclerental.auth;

import java.time.Duration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class LoginRateLimiter {
    private final StringRedisTemplate redis;
    public LoginRateLimiter(StringRedisTemplate redis) { this.redis = redis; }

    public void check(String ip) {
        String key = "login:" + ip;
        redis.opsForValue().setIfAbsent(key, "0", Duration.ofMinutes(1));
        Long count = redis.opsForValue().increment(key);
        if (count != null && count > 5) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many attempts. Try again in a minute");
        }
    }
}
