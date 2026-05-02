package com.projeto.domain.ai.controller;

import com.projeto.domain.ai.service.AiProcessingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
public class AiController {

    private final AiProcessingService aiProcessingService;

    public AiController(AiProcessingService aiProcessingService) {
        this.aiProcessingService = aiProcessingService;
    }

    @PostMapping("/transactions/upload")
    public ResponseEntity<Void> upload(
            @RequestParam MultipartFile file,
            @RequestParam String name,
            @RequestParam LocalDate start,
            @RequestParam LocalDate end,
            @RequestParam LocalDate date,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        aiProcessingService.processFile(file, userDetails, start, end, date, name);
        return ResponseEntity.ok().build();
    }

}
