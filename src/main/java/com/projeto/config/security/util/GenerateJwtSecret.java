package com.projeto.config.security.util;

import java.util.Base64;

import io.jsonwebtoken.Jwts;

public class GenerateJwtSecret {
    public static void main(String[] args) {
        String key = Jwts.SIG.HS256.key().build()
                .toString();
        byte[] encoded = Jwts.SIG.HS256.key().build().getEncoded();
        System.out.println(Base64.getEncoder().encodeToString(encoded));
    }
}