package com.langleague.service.mapper;

import com.langleague.domain.Word;
import com.langleague.service.dto.WordDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Word} and its DTO {@link WordDTO}.
 */
@Mapper(componentModel = "spring")
public interface WordMapper extends EntityMapper<WordDTO, Word> {}
