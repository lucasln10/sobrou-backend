package com.projeto.domain.dashboard.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardDTO(
        BigDecimal balance,
        DashboardSummaryDTO summary,
        List<CategoryTotalDTO> byCategory,
        List<YearlyTotalDTO> yearly
) {}
