package com.projeto.domain.dashboard.dto;

import java.math.BigDecimal;

public record MonthlyTotalDTO(
        String month,
        BigDecimal total
) {}
