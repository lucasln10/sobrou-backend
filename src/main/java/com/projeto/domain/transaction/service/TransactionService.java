package com.projeto.domain.transaction.service;

import com.projeto.domain.ai.dto.TransactionItemDTO;
import com.projeto.domain.extract.entity.ExtractStatus;
import com.projeto.domain.transaction.dto.TransactionCreateDTO;
import com.projeto.exceptions.BusinessException;
import com.projeto.domain.transaction.dto.TransactionDTO;
import com.projeto.domain.extract.entity.Extract;
import com.projeto.domain.transaction.entity.Transaction;
import com.projeto.domain.extract.service.ExtractService;
import com.projeto.domain.user.entity.User;
import com.projeto.domain.transaction.mapper.TransactionMapper;
import com.projeto.domain.transaction.repository.TransactionRepository;
import com.projeto.domain.user.repository.UserRepository;
import com.projeto.exceptions.ResourceNotFoundException;
import com.projeto.infrastructure.websocket.WebSocketEventType;
import com.projeto.infrastructure.websocket.dto.ProcessingPayloadDTO;
import com.projeto.infrastructure.websocket.publisher.Publisher;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

@Service
public class TransactionService {

    private final TransactionRepository repository;
    private final TransactionMapper transactionMapper;
    private final UserRepository userRepository;
    private final Publisher publisher;

    public TransactionService(TransactionRepository repository,
                              TransactionMapper transactionMapper,
                              UserRepository userRepository,
                              Publisher publisher
    ) {
        this.repository = repository;
        this.transactionMapper = transactionMapper;
        this.userRepository = userRepository;
        this.publisher = publisher;
    }

    public void createTransactions(TransactionItemDTO dto){
        if(dto == null) throw new BusinessException("Dto is null");
        Transaction transaction = repository.save(transactionMapper.toEntity(buildDTO(dto)));
        publisher.publishStatus(
                transaction.getUser(),
                WebSocketEventType.PROCESSING_DONE,
                "Pronto",
                new ProcessingPayloadDTO(
                        transaction.getExtract().getId().toString(),
                        transaction.getExtract().getName()
                )
        );
    }

    public TransactionCreateDTO buildDTO(TransactionItemDTO dto){
        return new TransactionCreateDTO(
                dto.date(),
                dto.start(),
                dto.end(),
                dto.localTransfer(),
                dto.amount(),
                dto.methodTransfer(),
                dto.type(),
                dto.category(),
                dto.user(),
                dto.extract()
        );
    }

    public Page<TransactionDTO> filterByDate(
            UserDetails userDetails,
            LocalDate start,
            LocalDate end,
            Pageable pageable
    ) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));
        int maxSize = 50;
        if (pageable.getPageSize() > maxSize) {
            pageable = PageRequest.of(
                    pageable.getPageNumber(),
                    maxSize,
                    pageable.getSort()
            );
        }
        Page<Transaction> page = null;
        if (start != null && end != null) {
            page = repository.findByUserIdAndDateBetween(user.getId(), start, end, pageable);
        } else if (start != null) {
            page = repository.findByUserIdAndDateGreaterThanEqual(user.getId(), start, pageable);
        } else if (end != null) {
            page = repository.findByUserIdAndDateLessThanEqual(user.getId(), end, pageable);
        } else {
            page = repository.findByUserId(user.getId(), pageable);
        }
        return page.map(transactionMapper::toDTO);
    }

    @Transactional
    public void deleteExtractAndTransactions(Extract extract, User user) {
        repository.deleteByExtractIdAndUserId(extract.getId(), user.getId());
    }

}
