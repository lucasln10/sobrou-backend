package com.projeto.domain.ai.service;

import org.springframework.stereotype.Service;

@Service
public class LoadPromptService {

    public String loadPrompt() {
        try (var in = getClass()
                .getClassLoader()
                .getResourceAsStream("prompts/v1.txt")) {
            if (in == null) throw new RuntimeException("Prompt minimal não encontrado");
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao carregar prompt minimal", e);
        }
    }
}
