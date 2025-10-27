package com.langleague.service.mapper;

import com.langleague.domain.AppUser;
import com.langleague.domain.Lesson;
import com.langleague.domain.UserVocabulary;
import com.langleague.domain.Word;
import com.langleague.service.dto.AppUserDTO;
import com.langleague.service.dto.LessonDTO;
import com.langleague.service.dto.UserVocabularyDTO;
import com.langleague.service.dto.WordDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link UserVocabulary} and its DTO {@link UserVocabularyDTO}.
 */
@Mapper(componentModel = "spring")
public interface UserVocabularyMapper extends EntityMapper<UserVocabularyDTO, UserVocabulary> {
    @Mapping(target = "appUser", source = "appUser", qualifiedByName = "appUserId")
    @Mapping(target = "lesson", source = "lesson", qualifiedByName = "lessonId")
    @Mapping(target = "word", source = "word", qualifiedByName = "wordId")
    UserVocabularyDTO toDto(UserVocabulary s);

    @Named("appUserId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    AppUserDTO toDtoAppUserId(AppUser appUser);

    @Named("lessonId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    LessonDTO toDtoLessonId(Lesson lesson);

    @Named("wordId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    WordDTO toDtoWordId(Word word);
}
