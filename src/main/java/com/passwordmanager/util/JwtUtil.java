package com.passwordmanager.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

    // 1. THE SECRET KEY 🔑
    // This is the "Digital Signature". If anyone changes the token, this key proves it was tampered with.
    // In a real job, this goes in application.properties. For now, we hardcode a strong key.
    public static final String SECRET = "5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437";

    // 2. GENERATE TOKEN
    // Takes a username (email) and creates a valid JWT Token
    public String generateToken(String userName) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userName);
    }

    private String createToken(Map<String, Object> claims, String userName) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userName) // The "Data" inside the badge (Who is this?)
                .setIssuedAt(new Date(System.currentTimeMillis())) // Created Time
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // Expires in 10 Hours
                .signWith(getSignKey(), SignatureAlgorithm.HS256) // Sign it!
                .compact();
    }

    // 3. HELPER METHOD TO GET KEY
    private Key getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    // 4. EXTRACT USERNAME (Used for validation)
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(getSignKey()).build().parseClaimsJws(token).getBody();
    }

    // 1. Check if the token is valid (Username matches AND not expired)
    public boolean validateToken(String token, org.springframework.security.core.userdetails.UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    // 2. Check if the token has passed its expiration time
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // 3. Helper to read the Expiration Date from the token
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
}