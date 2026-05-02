package com.projeto.domain.transaction.dto;

import com.projeto.domain.extract.entity.Extract;
import com.projeto.domain.user.entity.User;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionCreateDTO (
    LocalDate date,
    LocalDate startDate,
    LocalDate endDate,
    String localTransfer,
    BigDecimal amount,
    String methodTransfer,
    String type,
    String category,
    User user,
    Extract extract
){}
