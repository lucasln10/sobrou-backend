package com.projeto.infrastructure.sendToAi.service;

import com.projeto.domain.ai.service.AiParserService;
import com.projeto.domain.extract.entity.Extract;
import com.projeto.domain.user.entity.User;
import com.projeto.infrastructure.sendToAi.processor.BaseFileProcessorService;
import com.projeto.infrastructure.interfaces.TextExtractor;
import com.projeto.infrastructure.websocket.publisher.Publisher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

@Service
public class CsvFileService extends BaseFileProcessorService {

    public CsvFileService(
            @Qualifier("csvTextExtractor") TextExtractor extractor, AiParserService aiParserService, Publisher publisher
    ) {
        super(extractor, aiParserService, publisher);
    }
    @Override
    public void process(MultipartFile file, String name, LocalDate start, LocalDate end, LocalDate date, Extract extract, User user) {
        if (!name.endsWith(".csv")) return;
        sendToAi(file, start, end, date, extract, user);
    }

    @Override
    public boolean supports(String filename) {
        return filename.endsWith(".csv");
    }
}

