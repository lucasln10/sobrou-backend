package com.projeto.domain.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionDTO (
        String id,
        LocalDate date,
        LocalDate startDate,
        LocalDate endDate,
        String localTransfer,
        BigDecimal amount,
        String methodTransfer,
        String type,
        String category
) {
}
