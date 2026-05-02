package com.projeto.config.security.service;

import com.projeto.config.security.entity.RefreshToken;
import com.projeto.domain.user.entity.User;
import com.projeto.config.security.repository.RefreshTokenRepository;
import com.projeto.domain.user.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class RefreshTokenService {

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    private final RefreshTokenRepository repository;
    private final UserService userService;

    public RefreshTokenService(RefreshTokenRepository repository, UserService userService) {
        this.repository = repository;
        this.userService = userService;
    }

    @Transactional
    public String createRefreshToken(String email) {
        User user = userService.getUserByEmail(email);
        repository.deleteByUser(user);

        byte[] randomBytes = new byte[64];
        new SecureRandom().nextBytes(randomBytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(hashToken(rawToken));
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshExpiration));
        repository.save(refreshToken);
        return rawToken;
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erro ao hashear token", e);
        }
    }


    public RefreshToken verifyExpiration(String token) {
        RefreshToken refreshToken = repository.findByToken(hashToken(token))
                .orElseThrow(() -> new RuntimeException("Refresh token inválido"));
        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            repository.delete(refreshToken);
            throw new RuntimeException("Refresh token expirado");
        }
        return refreshToken;
    }

    @Transactional
    public void deleteByToken(String token) {
        repository.deleteByToken(token);
    }
}
