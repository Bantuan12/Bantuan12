package com.langleague.domain;

import static com.langleague.domain.BookTestSamples.*;
import static com.langleague.domain.ChapterTestSamples.*;
import static com.langleague.domain.LessonTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ChapterTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Chapter.class);
        Chapter chapter1 = getChapterSample1();
        Chapter chapter2 = new Chapter();
        assertThat(chapter1).isNotEqualTo(chapter2);

        chapter2.setId(chapter1.getId());
        assertThat(chapter1).isEqualTo(chapter2);

        chapter2 = getChapterSample2();
        assertThat(chapter1).isNotEqualTo(chapter2);
    }

    @Test
    void lessonTest() {
        Chapter chapter = getChapterRandomSampleGenerator();
        Lesson lessonBack = getLessonRandomSampleGenerator();

        chapter.addLesson(lessonBack);
        assertThat(chapter.getLessons()).containsOnly(lessonBack);
        assertThat(lessonBack.getChapter()).isEqualTo(chapter);

        chapter.removeLesson(lessonBack);
        assertThat(chapter.getLessons()).doesNotContain(lessonBack);
        assertThat(lessonBack.getChapter()).isNull();

        chapter.lessons(new HashSet<>(Set.of(lessonBack)));
        assertThat(chapter.getLessons()).containsOnly(lessonBack);
        assertThat(lessonBack.getChapter()).isEqualTo(chapter);

        chapter.setLessons(new HashSet<>());
        assertThat(chapter.getLessons()).doesNotContain(lessonBack);
        assertThat(lessonBack.getChapter()).isNull();
    }

    @Test
    void bookTest() {
        Chapter chapter = getChapterRandomSampleGenerator();
        Book bookBack = getBookRandomSampleGenerator();

        chapter.setBook(bookBack);
        assertThat(chapter.getBook()).isEqualTo(bookBack);

        chapter.book(null);
        assertThat(chapter.getBook()).isNull();
    }
}
