package com.projeto.domain.user.entity;

public enum Role {
    USER("User"),
    ADMIN("Administrador");

    private final String description;

    Role(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}