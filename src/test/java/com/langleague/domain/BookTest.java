package com.langleague.domain;

import static com.langleague.domain.BookTestSamples.*;
import static com.langleague.domain.ChapterTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BookTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Book.class);
        Book book1 = getBookSample1();
        Book book2 = new Book();
        assertThat(book1).isNotEqualTo(book2);

        book2.setId(book1.getId());
        assertThat(book1).isEqualTo(book2);

        book2 = getBookSample2();
        assertThat(book1).isNotEqualTo(book2);
    }

    @Test
    void chapterTest() {
        Book book = getBookRandomSampleGenerator();
        Chapter chapterBack = getChapterRandomSampleGenerator();

        book.addChapter(chapterBack);
        assertThat(book.getChapters()).containsOnly(chapterBack);
        assertThat(chapterBack.getBook()).isEqualTo(book);

        book.removeChapter(chapterBack);
        assertThat(book.getChapters()).doesNotContain(chapterBack);
        assertThat(chapterBack.getBook()).isNull();

        book.chapters(new HashSet<>(Set.of(chapterBack)));
        assertThat(book.getChapters()).containsOnly(chapterBack);
        assertThat(chapterBack.getBook()).isEqualTo(book);

        book.setChapters(new HashSet<>());
        assertThat(book.getChapters()).doesNotContain(chapterBack);
        assertThat(chapterBack.getBook()).isNull();
    }
}
