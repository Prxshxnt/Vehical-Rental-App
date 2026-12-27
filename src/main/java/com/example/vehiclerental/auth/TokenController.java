package com.example.vehiclerental.auth;

import java.util.Map;
import org.springframework.web.bind.annotation.*;
import com.example.vehiclerental.security.JwtService;

@RestController
@RequestMapping("/api/auth")
public class TokenController {
    private final RefreshTokenService tokens;
    private final JwtService jwt;

    public TokenController(RefreshTokenService tokens, JwtService jwt) {
        this.tokens = tokens;
        this.jwt = jwt;
    }

    public record TokenRequest(String refreshToken) {}

    @PostMapping("/refresh")
    public Map<String, String> refresh(@RequestBody TokenRequest req) {
        String email = tokens.consume(req.refreshToken());
        return Map.of("accessToken", jwt.generateToken(email),
                      "refreshToken", tokens.issue(email));
    }

    @PostMapping("/logout")
    public void logout(@RequestBody TokenRequest req) {
        tokens.revoke(req.refreshToken());
    }
}
