package com.projeto.domain.extract.mapper;

import com.projeto.domain.extract.dto.ExtractDTO;
import com.projeto.domain.extract.dto.ExtractRequest;
import com.projeto.domain.extract.entity.Extract;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ExtractMapper {

    Extract toEntity(ExtractDTO dto);
    ExtractDTO toDTO (Extract extract);
    Extract requestEntity(ExtractRequest request);
}
