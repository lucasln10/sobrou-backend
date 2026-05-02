package com.projeto.infrastructure.interfaces;

import com.projeto.domain.ai.dto.TransactionListDTO;
import dev.langchain4j.service.*;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface AssistantAiService {

    @SystemMessage("{{prompt}}")
    TransactionListDTO handleResult(@UserMessage String message, @V("prompt") String prompt);
}