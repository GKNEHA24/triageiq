package com.triageiq.api.security;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private static final long TOKEN_SECONDS = 3600;

    private final JwtEncoder jwtEncoder;
    private final PasswordEncoder passwordEncoder;
    private final String adminUser;
    private final String adminPasswordHash;

    public AuthController(JwtEncoder jwtEncoder,
                          PasswordEncoder passwordEncoder,
                          @Value("${triageiq.auth.username}") String adminUser,
                          @Value("${triageiq.auth.password}") String adminPassword) {
        this.jwtEncoder = jwtEncoder;
        this.passwordEncoder = passwordEncoder;
        this.adminUser = adminUser;
        this.adminPasswordHash = passwordEncoder.encode(adminPassword);
    }

    public record LoginRequest(String username, String password) {
    }

    public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
    }

    @PostMapping("/login")
    public TokenResponse login(@RequestBody LoginRequest request) {
        String username = request.username() == null ? "" : request.username();
        String password = request.password() == null ? "" : request.password();

        boolean passwordOk = passwordEncoder.matches(password, adminPasswordHash);
        boolean userOk = adminUser.equals(username);
        if (!(userOk && passwordOk)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid credentials");
        }

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("triageiq")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(TOKEN_SECONDS))
                .subject(username)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", TOKEN_SECONDS);
    }
}
