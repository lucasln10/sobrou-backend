package com.projeto.domain.extract.dto;

import com.projeto.domain.user.entity.User;

import java.time.LocalDate;

public record ExtractRequest(
        String name,
        User user,
        String status,
        String bankName,
        LocalDate date,
        LocalDate start,
        LocalDate end
) {
}
