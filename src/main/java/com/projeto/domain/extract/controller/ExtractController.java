package com.projeto.domain.extract.controller;

import com.projeto.domain.extract.dto.ExtractDTO;
import com.projeto.domain.extract.service.ExtractService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/extract")
public class ExtractController {

    private final ExtractService extractService;

    public ExtractController(ExtractService extractService) {
        this.extractService = extractService;
    }

    @GetMapping("/getAll")
    public ResponseEntity<Page<ExtractDTO>> getAllExtract(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("date").descending()
        );

        return ResponseEntity.ok(
                extractService.getAllExtractByUser(userDetails, pageable)
        );
    }

    @DeleteMapping("/delete")
    public ResponseEntity<Void> deleteExtract(@RequestParam String id, @AuthenticationPrincipal UserDetails userDetails) {
        extractService.deleteExtractAndTransactions(Long.valueOf(id), userDetails);
        return ResponseEntity.ok().build();
    }
}
