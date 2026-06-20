package com.exemplo.secrest.security.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.time.ZonedDateTime;

@Service
public class JwtTokenService {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    public String generateToken(UserDetailsImpl userDetails) {
        return JWT.create()
                .withIssuer("secrest-api")
                .withSubject(userDetails.getUsername())
                .withExpiresAt(ZonedDateTime.now().plusSeconds(expiration / 1000).toInstant())
                .sign(Algorithm.HMAC256(secret));
    }

    public String getSubjectFromToken(String token) {
        return JWT.require(Algorithm.HMAC256(secret))
                .withIssuer("secrest-api")
                .build()
                .verify(token)
                .getSubject();
    }
}