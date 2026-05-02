package com.projeto.config.ai;

import com.projeto.infrastructure.interfaces.AssistantAiService;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class AssistantConfig {

    @Value("${ai.api.url}")
    private String url;
    @Value("${ai.api.model}")
    private String model;

    @Bean
    public OllamaChatModel ollamaChatModel(){
        return OllamaChatModel.builder()
                .baseUrl(url)
                .modelName(model)
                .timeout(Duration.ofSeconds(300))
                .build();
    }

    @Bean
    public AssistantAiService assistant(OllamaChatModel ollamaChatModel){
        return AiServices.builder(AssistantAiService.class)
                .chatModel(ollamaChatModel)
                .build();
    }
}
