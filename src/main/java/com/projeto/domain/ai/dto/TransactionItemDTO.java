package com.projeto.domain.ai.dto;

import com.projeto.domain.extract.entity.Extract;
import com.projeto.domain.user.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionItemDTO(
        Extract extract,
        User user,
        LocalDate start,
        LocalDate end,
        LocalDate date,
        String type,
        BigDecimal amount,
        String methodTransfer,
        String localTransfer,
        String category
) {}