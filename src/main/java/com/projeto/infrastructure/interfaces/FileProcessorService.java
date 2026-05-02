package com.projeto.infrastructure.interfaces;

import com.projeto.domain.extract.entity.Extract;
import com.projeto.domain.user.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

public interface FileProcessorService {
    void process(MultipartFile file, String name, LocalDate start, LocalDate end, LocalDate date, Extract extract, User user);
    boolean supports(String filename);
}
