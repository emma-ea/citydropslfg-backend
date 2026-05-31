/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.config;

import com.oddlycodes.exception.AppException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 *
 * @author root
 */
@ApplicationScoped
public class JwtProvider {

    @Inject
    @ConfigProperty(name = "jwt.secret")
    private String secret;

    @Inject
    @ConfigProperty(name = "jwt.issuer", defaultValue = "citydrop")
    private String issuer;

    @Inject
    @ConfigProperty(name = "jwt.ttl-seconds", defaultValue = "86400")
    private long ttlSeconds;

    private SecretKey key;

    @PostConstruct
    void init() {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException(
                    "jwt.secret must be at least 32 bytes for HS256; got " + bytes.length);
        }
        this.key = new SecretKeySpec(bytes, "HmacSHA256");
    }

    public String issue(String playerId, String username, String handle) {
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(issuer)
                .subject(playerId)
                .claim("username", username)
                .claim("handle", handle)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(key)
                .compact();
    }

    public Claims verify(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .requireIssuer(issuer)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new AppException("Invalid or expired token");
        }
    }

}
