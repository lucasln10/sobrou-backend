package com.projeto.infrastructure.sendToAi.processor;

import com.projeto.domain.ai.service.AiParserService;
import com.projeto.domain.extract.entity.Extract;
import com.projeto.domain.user.entity.User;
import com.projeto.exceptions.BusinessException;
import com.projeto.infrastructure.interfaces.FileProcessorService;
import com.projeto.infrastructure.interfaces.TextExtractor;
import com.projeto.infrastructure.websocket.WebSocketEventType;
import com.projeto.infrastructure.websocket.dto.ProcessingPayloadDTO;
import com.projeto.infrastructure.websocket.publisher.Publisher;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;

public abstract class BaseFileProcessorService implements FileProcessorService {


    private final TextExtractor extractor;
    private final AiParserService aiParserService;
    private final Publisher publisher;

    public BaseFileProcessorService(TextExtractor extractor, AiParserService aiParserService, Publisher publisher) {
        this.extractor = extractor;
        this.aiParserService = aiParserService;
        this.publisher = publisher;
    }

    protected void sendToAi(MultipartFile file, LocalDate start, LocalDate end, LocalDate date, Extract extract, User user) {
        try {
            String text = extractor.extract(file);
            publisher.publishStatus(
                    user,
                    WebSocketEventType.PROCESSING_STATUS,
                    "Texto extraido",
                    new ProcessingPayloadDTO(
                            extract.getId().toString(),
                            extract.getName()
                    )
            );
            aiParserService.parse(text, start, end, date, extract, user);
        } catch (Exception e) {
            throw new BusinessException("erro ao processar arquivo " + e.getMessage());
        }
    }
}