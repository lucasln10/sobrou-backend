package com.projeto.domain.extract.dto;


import java.time.LocalDate;

public record ExtractDTO (
        String id,
        String name,
        String status,
        String bankName,
        LocalDate date,
        LocalDate start,
        LocalDate end
){}
