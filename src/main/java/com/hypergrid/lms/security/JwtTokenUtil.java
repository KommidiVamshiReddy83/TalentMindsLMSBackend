package com.hypergrid.lms.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;



@Component
public class JwtTokenUtil {

    // SECRET KEY (use long random text in real apps)
    private static final String SECRET = "my_super_secret_key_which_is_very_long_123456789";

    // TOKEN VALIDITY – 1 DAY (in milliseconds)
    private final long EXPIRATION = 24 * 60 * 60 * 1000;

    // Convert SECRET String → Key object
    private static Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    // 1️ GENERATE JWT TOKEN

    public String generateToken(String email,String role) {
        return Jwts.builder()
                .setSubject(email)            // email stored inside token
               .claim("role",role) //ading role into token
                .setIssuedAt(new Date())       // token created time
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION)) // expiry
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)  // signed token
                .compact();
    }
    // 2 extract role (returns the string saved under "role")
    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }


    // 3 EXTRACT EMAIL FROM TOKEN

    public  String extractEmail(String token) {
        return getClaims(token).getSubject();  // subject = email
    }


    // 4 VALIDATE TOKEN

    public boolean validateToken(String token, String email) {
        String extractedEmail = extractEmail(token);
        return (email.equals(extractedEmail) && !isTokenExpired(token));
    }


    // 5 CHECK TOKEN EXPIRY

    private boolean isTokenExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }


    // 6 PARSE CLAIMS (important)

    private static Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
