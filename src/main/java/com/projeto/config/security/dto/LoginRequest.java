package com.projeto.config.security.dto;

public record LoginRequest(
        String email,
        String password
) {}
