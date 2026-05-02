package com.projeto.infrastructure.interfaces;

import org.springframework.web.multipart.MultipartFile;

public interface TextExtractor {
    String extract(MultipartFile file);
}
