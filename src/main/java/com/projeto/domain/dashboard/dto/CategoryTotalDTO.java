package com.projeto.domain.dashboard.dto;

import java.math.BigDecimal;

public record CategoryTotalDTO(
        String category,
        BigDecimal total
) {}
