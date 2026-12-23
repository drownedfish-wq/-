package com.cxx.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;
import java.util.Map;

public class JwtUtil {
    private static final long time = 1000*60*60*24;
    private static final String signature = "username";
    public static String GenerateJwt(Map<String, Object> claims) {
        return Jwts.builder()
                .addClaims(claims)
                .signWith(SignatureAlgorithm.HS256, signature)
                .setExpiration(new Date(System.currentTimeMillis()+time))
                .compact();
    }
}
