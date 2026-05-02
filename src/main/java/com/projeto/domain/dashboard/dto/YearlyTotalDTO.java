package com.projeto.domain.dashboard.dto;

import java.math.BigDecimal;

public record YearlyTotalDTO (
        Integer year,
        BigDecimal total
){}
