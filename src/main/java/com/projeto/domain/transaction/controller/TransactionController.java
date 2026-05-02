package com.projeto.domain.transaction.controller;

import com.projeto.domain.transaction.dto.PageResponse;
import com.projeto.domain.transaction.dto.TransactionDTO;
import com.projeto.domain.transaction.service.TransactionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;


@RestController
@RequestMapping("/api")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/transactions")
    public ResponseEntity<PageResponse<TransactionDTO>> getUserTransactions(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        if (start != null && end != null && start.isAfter(end)) {
            throw new IllegalArgumentException("Data inicial não pode ser maior que a final");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("date").descending());

        Page<TransactionDTO> pages =
                transactionService.filterByDate(userDetails, start, end, pageable);

        return ResponseEntity.ok(
                new PageResponse<>(
                        pages.getContent(),
                        pages.getNumber(),
                        pages.getSize(),
                        pages.getTotalElements(),
                        pages.getTotalPages(),
                        pages.isLast()
                )
        );
    }
}
