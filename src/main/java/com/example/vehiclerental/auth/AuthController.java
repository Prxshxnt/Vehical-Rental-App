package com.example.vehiclerental.auth;

import java.util.Map;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.example.vehiclerental.security.JwtService;
import com.example.vehiclerental.user.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final RefreshTokenService tokens;

    @org.springframework.beans.factory.annotation.Autowired
    private LoginRateLimiter limiter;

    public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt, RefreshTokenService tokens) {
        this.users = users; this.encoder = encoder; this.jwt = jwt; this.tokens = tokens;
    }

    public record Register(@NotBlank @Size(max = 100) String name,
                           @NotBlank @Email @Size(max = 150) String email,
                           @NotBlank @Size(min = 8, max = 64) String password) {}
    public record Login(@NotBlank String email, @NotBlank String password) {}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody Register r) {
        users.save(new User(r.name(), r.email().toLowerCase(), encoder.encode(r.password()), Role.USER));
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody Login r,
            jakarta.servlet.http.HttpServletRequest request) {
        limiter.check(request.getRemoteAddr());
        var user = users.findByEmail(r.email().toLowerCase())
                .filter(u -> encoder.matches(r.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        return Map.of("accessToken", jwt.generateToken(user.getEmail()),
                      "refreshToken", tokens.issue(user.getEmail()),
                      "role", user.getRole().name());
    }
}
