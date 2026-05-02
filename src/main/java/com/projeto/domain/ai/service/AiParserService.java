package com.projeto.domain.ai.service;

import com.projeto.domain.ai.dto.TransactionItemDTO;
import com.projeto.domain.ai.dto.TransactionListDTO;
import com.projeto.domain.extract.entity.Extract;
import com.projeto.domain.transaction.service.TransactionService;
import com.projeto.domain.user.entity.User;
import com.projeto.infrastructure.interfaces.AssistantAiService;
import com.projeto.infrastructure.websocket.WebSocketEventType;
import com.projeto.infrastructure.websocket.dto.ProcessingPayloadDTO;
import com.projeto.infrastructure.websocket.publisher.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class AiParserService {

    private static final Logger log = LoggerFactory.getLogger(AiParserService.class);
    private static final int MAX_ATTEMPTS = 3;

    private final LoadPromptService loadPromptService;
    private final AssistantAiService assistantAiService;
    private final TransactionService transactionService;
    private final Publisher publisher;

    public AiParserService(LoadPromptService loadPromptService, AssistantAiService assistantAiService, TransactionService transactionService, Publisher publisher) {
        this.loadPromptService = loadPromptService;
        this.assistantAiService = assistantAiService;
        this.transactionService = transactionService;
        this.publisher = publisher;
    }

    public void parse(String text, LocalDate start, LocalDate end, LocalDate date, Extract extract, User user){
        TransactionListDTO response = tryParseWithRetry(text, start, end, date, extract, user);
        if (!isValid(response)){
            throw new RuntimeException("Falha ao processar bloco com ambas IAs");
        }
        response.transactions()
                .forEach(transactionService::createTransactions);
    }

    private TransactionListDTO tryParseWithRetry(String text, LocalDate start, LocalDate end, LocalDate date, Extract extract, User user){
        String prompt = loadPromptService.loadPrompt();
        Exception lastError = null;
        publisher.publishStatus(
                user,
                WebSocketEventType.PROCESSING_STATUS,
                "IA processando texto",
                new ProcessingPayloadDTO(
                        extract.getId().toString(),
                        extract.getName()
                )
        );
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                log.info("Tentativa {}/{}", attempt, MAX_ATTEMPTS);
                TransactionListDTO result = assistantAiService.handleResult(text, prompt);

                if (isValid(result)) return buildItem(result, start, end, date, extract, user);

                log.warn("Tentativa {} retornou resposta inválida", attempt);

            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Erro em argumentos passados" + e.getMessage());
            } catch (Exception e) {
                lastError = e;
                log.error("Tentativa {} falhou: {}", attempt, e.getMessage());
                sleep(1000L * attempt);
            }
        }

        throw new RuntimeException("Falha após " + MAX_ATTEMPTS + " tentativas", lastError);
    }

    private boolean isValid(TransactionListDTO response) {
        return response != null
                && response.transactions() != null
                && !response.transactions().isEmpty()
                && response.transactions().stream().allMatch(t ->
                t.localTransfer() != null &&
                        t.category() != null &&
                        t.type() != null &&
                        (t.type().equalsIgnoreCase("IN") || t.type().equalsIgnoreCase("OUT")) &&
                        t.amount() != null &&
                        t.amount().compareTo(BigDecimal.ZERO) > 0
        );
    }

    private TransactionListDTO buildItem(TransactionListDTO dto, LocalDate start, LocalDate end, LocalDate date, Extract extract, User user){
        List<TransactionItemDTO> item = dto.transactions().stream()
                .map(e -> {
                    return new TransactionItemDTO(
                            extract,
                            user,
                            start,
                            end,
                            date,
                            e.type(),
                            e.amount(),
                            e.methodTransfer(),
                            e.localTransfer(),
                            e.category()
                    );
                })
                .toList();

        return new TransactionListDTO(item);
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
