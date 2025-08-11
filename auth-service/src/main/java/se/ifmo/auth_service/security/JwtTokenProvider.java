package se.ifmo.auth_service.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;
    
    @Value("${jwt.expiration}")
    private long jwtExpiration;

    public CompletableFuture<String> generateToken(String username) {
        return CompletableFuture.supplyAsync(() -> {
            Date now = new Date();
            Date expiryDate = new Date(now.getTime() + jwtExpiration);
            
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            
            return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
        });
    }

    public CompletableFuture<Boolean> validateToken(String token) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
                Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
                return true;
            } catch (Exception ex) {
                return false;
            }
        });
    }
}