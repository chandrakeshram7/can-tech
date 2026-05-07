package com.etharaAI.team_task_manager.utils;

import com.etharaAI.team_task_manager.entity.Users;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtUtils {

    @Value("${JWT_SECRET_KEY}")
    private String JWT_SECRET_KEY;

    private SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(JWT_SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

    public String getAccessToken(Users user){
        return Jwts.builder()
                .subject(user.getId().toString())
                .signWith(getSecretKey())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 10 * 60 * 1000))
                .compact();
    }

    public String getRefreshToken(Users user){
        return Jwts.builder()
                .subject(user.getId().toString())
                .signWith(getSecretKey())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 60 * 60 * 1000L * 24 * 30 ))
                .compact();
    }

    public Long getIdFromToken(String token){
        return Long.valueOf(
                Jwts.parser()
                        .verifyWith(getSecretKey())
                        .build()
                        .parseSignedClaims(token)
                        .getPayload()
                        .getSubject()
        );
    }





}
