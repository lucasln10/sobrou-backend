package com.projeto.domain.ai.service;

import com.projeto.domain.extract.entity.Extract;
import com.projeto.domain.extract.service.ExtractService;
import com.projeto.domain.transaction.service.TransactionService;
import com.projeto.domain.user.entity.User;
import com.projeto.domain.user.repository.UserRepository;
import com.projeto.exceptions.ResourceNotFoundException;
import com.projeto.infrastructure.interfaces.FileProcessorService;
import com.projeto.infrastructure.websocket.WebSocketEventType;
import com.projeto.infrastructure.websocket.dto.ProcessingPayloadDTO;
import com.projeto.infrastructure.websocket.publisher.Publisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Service
public class AiProcessingService {

    private final ExtractService extractService;
    private final List<FileProcessorService> processors;
    private final Publisher publisher;
    private final UserRepository userRepository;

    public AiProcessingService(ExtractService extractService, List<FileProcessorService> processors, Publisher publisher, UserRepository userRepository) {
        this.extractService = extractService;
        this.processors = processors;
        this.publisher = publisher;
        this.userRepository = userRepository;
    }

    public void processFile(
            MultipartFile file,
            UserDetails userDetails,
            LocalDate start,
            LocalDate end,
            LocalDate date,
            String bank
    ) {
        Extract extract = extractService.createExtract(file, userDetails, bank, start, end, date);
        FileProcessorService processor = processors.stream()
                .filter(p -> p.supports(file.getOriginalFilename()))
                .findFirst()
                .orElseThrow();
        String name = file.getOriginalFilename();
        User user = getUser(userDetails);
        publisher.publishStatus(getUser(userDetails),
                WebSocketEventType.PROCESSING_STATUS,
                "Processamento iniciado",
                new ProcessingPayloadDTO(
                        extract.getId().toString(),
                        extract.getName()
                ));
        processor.process(file, name, start, end, date, extract, user);

    }

    private User getUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
    }

}