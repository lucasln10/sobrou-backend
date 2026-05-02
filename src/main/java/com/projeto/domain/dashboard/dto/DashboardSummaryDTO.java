package com.projeto.domain.dashboard.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record DashboardSummaryDTO(
        @JsonProperty("totalIn")
        BigDecimal totalIn,
        @JsonProperty("totalOut")
        BigDecimal totalOut
) {}