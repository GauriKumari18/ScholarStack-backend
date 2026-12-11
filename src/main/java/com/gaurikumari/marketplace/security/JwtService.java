package com.gaurikumari.marketplace.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    private static final int MIN_KEY_BYTES = 32; // 256 bits
    private static final String TOKEN_VERSION_CLAIM = "tv";

    private final Key signingKey;
    private final long expirationMs;

    public JwtService(@Value("${jwt.secret}") String base64Secret,
                      @Value("${jwt.expiration-ms:86400000}") long expirationMs) { // default 24h

        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(base64Secret);
        } catch (RuntimeException e) {
            throw new IllegalStateException("JWT_SECRET must be a Base64-encoded value", e);
        }
        if (keyBytes.length < MIN_KEY_BYTES) {
            throw new IllegalStateException("JWT_SECRET must decode to at least 256 bits (32 bytes)");
        }

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
    }

    // Subject = email, issued-at, expiration, and the user's token version
    public String generateToken(UserDetails userDetails) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim(TOKEN_VERSION_CLAIM, tokenVersionOf(userDetails))
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + expirationMs))
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    public Date extractExpiration(String token) {
        return parseClaims(token).getExpiration();
    }

    // Valid = right user, correctly signed, not expired, and not revoked by a password change/reset
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            return extractUsername(token).equals(userDetails.getUsername())
                    && !extractExpiration(token).before(new Date())
                    && extractTokenVersion(token) == tokenVersionOf(userDetails);
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // True if the signature matches our key. An expired token still has a valid signature.
    public boolean validateSignature(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Tokens issued before this claim existed count as -1, so they are rejected (one forced re-login)
    private int extractTokenVersion(String token) {
        Integer version = parseClaims(token).get(TOKEN_VERSION_CLAIM, Integer.class);
        return version == null ? -1 : version;
    }

    private int tokenVersionOf(UserDetails userDetails) {
        return userDetails instanceof CustomUserDetails details ? details.getUser().getTokenVersion() : 0;
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

}