package com.projeto.domain.transaction.mapper;

import com.projeto.domain.transaction.dto.TransactionCreateDTO;
import com.projeto.domain.transaction.dto.TransactionDTO;
import com.projeto.domain.transaction.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    TransactionDTO toDTO(Transaction transaction);

    Transaction toEntity(TransactionCreateDTO dto);
}