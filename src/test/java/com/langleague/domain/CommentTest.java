package com.langleague.domain;

import static com.langleague.domain.AppUserTestSamples.*;
import static com.langleague.domain.CommentTestSamples.*;
import static com.langleague.domain.LessonTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class CommentTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Comment.class);
        Comment comment1 = getCommentSample1();
        Comment comment2 = new Comment();
        assertThat(comment1).isNotEqualTo(comment2);

        comment2.setId(comment1.getId());
        assertThat(comment1).isEqualTo(comment2);

        comment2 = getCommentSample2();
        assertThat(comment1).isNotEqualTo(comment2);
    }

    @Test
    void appUserTest() {
        Comment comment = getCommentRandomSampleGenerator();
        AppUser appUserBack = getAppUserRandomSampleGenerator();

        comment.setAppUser(appUserBack);
        assertThat(comment.getAppUser()).isEqualTo(appUserBack);

        comment.appUser(null);
        assertThat(comment.getAppUser()).isNull();
    }

    @Test
    void lessonTest() {
        Comment comment = getCommentRandomSampleGenerator();
        Lesson lessonBack = getLessonRandomSampleGenerator();

        comment.setLesson(lessonBack);
        assertThat(comment.getLesson()).isEqualTo(lessonBack);

        comment.lesson(null);
        assertThat(comment.getLesson()).isNull();
    }
}
