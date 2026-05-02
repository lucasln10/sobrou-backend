package com.projeto.domain.extract.service;

import com.projeto.domain.extract.dto.ExtractDTO;
import com.projeto.domain.extract.dto.ExtractRequest;
import com.projeto.domain.extract.entity.Extract;
import com.projeto.domain.extract.entity.ExtractStatus;
import com.projeto.domain.transaction.service.TransactionService;
import com.projeto.domain.user.entity.User;
import com.projeto.domain.extract.mapper.ExtractMapper;
import com.projeto.domain.extract.repository.ExtractRepository;
import com.projeto.domain.user.repository.UserRepository;
import com.projeto.exceptions.BusinessException;
import com.projeto.exceptions.FileValidationException;
import com.projeto.exceptions.ResourceNotFoundException;
import com.projeto.infrastructure.websocket.WebSocketEventType;
import com.projeto.infrastructure.websocket.dto.ProcessingPayloadDTO;
import com.projeto.infrastructure.websocket.publisher.Publisher;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Optional;


@Service
public class ExtractService {

    private static final Logger log = LoggerFactory.getLogger(ExtractService.class);

    private final ExtractRepository extractRepository;
    private final ExtractMapper extractMapper;
    private final UserRepository userRepository;
    private final Publisher publisher;
    private final TransactionService transactionService;

    public ExtractService(ExtractRepository extractRepository, ExtractMapper extractMapper, UserRepository userRepository, Publisher publisher, TransactionService transactionService) {
        this.extractRepository = extractRepository;
        this.extractMapper = extractMapper;
        this.userRepository = userRepository;
        this.publisher = publisher;
        this.transactionService = transactionService;
    }

    public Extract save(ExtractRequest request) {
        if (request == null) throw new ResourceNotFoundException("Extrato nao pode ser null");
        Extract extract = extractMapper.requestEntity(request);
        return extractRepository.save(extract);
    }

    public Extract createExtract(
            MultipartFile file,
            UserDetails userDetails,
            String bank,
            LocalDate start,
            LocalDate end,
            LocalDate date
    ) {
        User user = getUser(userDetails);
        String name = validateFileStructure(file);
        if (validateDuplicateFile(name)) throw new FileValidationException("Arquivo já existe");
        ExtractRequest request = new ExtractRequest(
                name,
                user,
                ExtractStatus.PROCESSING.name(),
                bank,
                date,
                start,
                end
        );
        Extract extract = save(request);
        updateStatus(extract, ExtractStatus.VALIDATED);
        publisher.publishStatus(
                user,
                WebSocketEventType.PROCESSING_STATUS,
                "Arquivo Validado",
                new ProcessingPayloadDTO(
                        extract.getId().toString(),
                        extract.getName()
                  )
        );
        return extract;
    }

    @Transactional
    public ExtractDTO update(ExtractDTO extract) {
        if (extract == null) throw new ResourceNotFoundException("Extrato nao pode ser null");

        Extract existingExtract = extractRepository.findById(Long.valueOf(extract.id()))
                .orElseThrow(() -> new ResourceNotFoundException("Extrato nao encontrado pelo ID"));

        Extract newExtract = new Extract(
                existingExtract.getId(),
                extract.name() == null ? existingExtract.getName() : extract.name(),
                existingExtract.getUser(),
                extract.status(),
                extract.bankName() == null ? existingExtract.getBankName() : extract.bankName(),
                extract.date() == null ? existingExtract.getDate() : extract.date(),
                extract.start() == null ? existingExtract.getStart() : extract.start(),
                extract.end() == null ? existingExtract.getEnd() : extract.end()
        );

        extractRepository.save(newExtract);
        return extractMapper.toDTO(newExtract);
    }

    @Transactional
    public void updateStatus(Extract extract, ExtractStatus status) {
        if (extract == null || status == null) throw new ResourceNotFoundException("Extrato ou status nao pode ser null");
        extract.setStatus(status.name());
        extractRepository.save(extract);
    }

    @Transactional
    public boolean delete(String id, UserDetails userDetails) {
        try {
            if (id == null) {
                throw new ResourceNotFoundException("Extrato nao pode ser null");
            }

            if (userDetails == null) {
                throw new BusinessException("UserDetails null");
            }

            User user = userRepository.findByEmail(userDetails.getUsername())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            Extract existingExtract = extractRepository
                    .findByIdAndUserId(Long.valueOf(id), user.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Extrato nao encontrado para este usuario"));
            extractRepository.delete(existingExtract);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Delete extract fail " + e.getMessage());
        }
    }

    @Transactional
    public void deleteExtractAndTransactions(Long extractId, UserDetails userDetails) {
        User user = getUser(userDetails);
        Extract extract = getById(extractId, user);
        transactionService.deleteExtractAndTransactions(extract, user);
        delete(extract);
    }

    public ExtractDTO findByName (String name) {
        return extractMapper.toDTO(extractRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Extrato nao encontrado pelo Name")));
    }

    public Page<ExtractDTO> getAllExtractByUser(
            UserDetails userDetails,
            Pageable pageable
    ) {
        if (userDetails == null) {
            throw new ResourceNotFoundException("Usuario nao pode ser null");
        }
        User user = getUser(userDetails);
        Page<Extract> extractsPage =
                extractRepository.findByUserId(user.getId(), pageable);
        return extractsPage
                .map(extractMapper::toDTO);
    }

    public Extract getById(Long extractId, User user) {
        return extractRepository
                .findByIdAndUserId(extractId, user.getId())
                .orElseThrow(() ->
                        new BusinessException("Extrato não encontrado ou não pertence ao usuário")
                );
    }

    private User getUser(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
    }

    @Transactional
    public void delete(Extract extract) {
        extractRepository.delete(extract);
    }

    private String validateFileStructure(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new FileValidationException("Arquivo vazio ou inexistente");
        }

        String name = Optional.ofNullable(file.getOriginalFilename())
                .map(String::toLowerCase)
                .orElseThrow(() -> new FileValidationException("Nome inválido"));

        if (!isSupportedExtension(name)) {
            throw new FileValidationException("Formato não suportado");
        }

        if (file.getSize() > 10*1024*1024) {
            throw new FileValidationException("Arquivo maior que 10MB");
        }

        return name;
    }
    private boolean isSupportedExtension(String name) {
        return name.endsWith(".pdf")
                || name.endsWith(".xlsx")
                || name.endsWith(".csv");
    }

    private boolean validateDuplicateFile(String name) {
        return extractRepository.existsByName(name);
    }
}
