package com.langleague.domain;

import static com.langleague.domain.ChapterTestSamples.*;
import static com.langleague.domain.CommentTestSamples.*;
import static com.langleague.domain.LessonSkillTestSamples.*;
import static com.langleague.domain.LessonTestSamples.*;
import static com.langleague.domain.LessonWordTestSamples.*;
import static com.langleague.domain.MediaFileTestSamples.*;
import static com.langleague.domain.UserProgressTestSamples.*;
import static com.langleague.domain.UserVocabularyTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LessonTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Lesson.class);
        Lesson lesson1 = getLessonSample1();
        Lesson lesson2 = new Lesson();
        assertThat(lesson1).isNotEqualTo(lesson2);

        lesson2.setId(lesson1.getId());
        assertThat(lesson1).isEqualTo(lesson2);

        lesson2 = getLessonSample2();
        assertThat(lesson1).isNotEqualTo(lesson2);
    }

    @Test
    void lessonWordTest() {
        Lesson lesson = getLessonRandomSampleGenerator();
        LessonWord lessonWordBack = getLessonWordRandomSampleGenerator();

        lesson.addLessonWord(lessonWordBack);
        assertThat(lesson.getLessonWords()).containsOnly(lessonWordBack);
        assertThat(lessonWordBack.getLesson()).isEqualTo(lesson);

        lesson.removeLessonWord(lessonWordBack);
        assertThat(lesson.getLessonWords()).doesNotContain(lessonWordBack);
        assertThat(lessonWordBack.getLesson()).isNull();

        lesson.lessonWords(new HashSet<>(Set.of(lessonWordBack)));
        assertThat(lesson.getLessonWords()).containsOnly(lessonWordBack);
        assertThat(lessonWordBack.getLesson()).isEqualTo(lesson);

        lesson.setLessonWords(new HashSet<>());
        assertThat(lesson.getLessonWords()).doesNotContain(lessonWordBack);
        assertThat(lessonWordBack.getLesson()).isNull();
    }

    @Test
    void lessonSkillTest() {
        Lesson lesson = getLessonRandomSampleGenerator();
        LessonSkill lessonSkillBack = getLessonSkillRandomSampleGenerator();

        lesson.addLessonSkill(lessonSkillBack);
        assertThat(lesson.getLessonSkills()).containsOnly(lessonSkillBack);
        assertThat(lessonSkillBack.getLesson()).isEqualTo(lesson);

        lesson.removeLessonSkill(lessonSkillBack);
        assertThat(lesson.getLessonSkills()).doesNotContain(lessonSkillBack);
        assertThat(lessonSkillBack.getLesson()).isNull();

        lesson.lessonSkills(new HashSet<>(Set.of(lessonSkillBack)));
        assertThat(lesson.getLessonSkills()).containsOnly(lessonSkillBack);
        assertThat(lessonSkillBack.getLesson()).isEqualTo(lesson);

        lesson.setLessonSkills(new HashSet<>());
        assertThat(lesson.getLessonSkills()).doesNotContain(lessonSkillBack);
        assertThat(lessonSkillBack.getLesson()).isNull();
    }

    @Test
    void mediaFileTest() {
        Lesson lesson = getLessonRandomSampleGenerator();
        MediaFile mediaFileBack = getMediaFileRandomSampleGenerator();

        lesson.addMediaFile(mediaFileBack);
        assertThat(lesson.getMediaFiles()).containsOnly(mediaFileBack);
        assertThat(mediaFileBack.getLesson()).isEqualTo(lesson);

        lesson.removeMediaFile(mediaFileBack);
        assertThat(lesson.getMediaFiles()).doesNotContain(mediaFileBack);
        assertThat(mediaFileBack.getLesson()).isNull();

        lesson.mediaFiles(new HashSet<>(Set.of(mediaFileBack)));
        assertThat(lesson.getMediaFiles()).containsOnly(mediaFileBack);
        assertThat(mediaFileBack.getLesson()).isEqualTo(lesson);

        lesson.setMediaFiles(new HashSet<>());
        assertThat(lesson.getMediaFiles()).doesNotContain(mediaFileBack);
        assertThat(mediaFileBack.getLesson()).isNull();
    }

    @Test
    void commentTest() {
        Lesson lesson = getLessonRandomSampleGenerator();
        Comment commentBack = getCommentRandomSampleGenerator();

        lesson.addComment(commentBack);
        assertThat(lesson.getComments()).containsOnly(commentBack);
        assertThat(commentBack.getLesson()).isEqualTo(lesson);

        lesson.removeComment(commentBack);
        assertThat(lesson.getComments()).doesNotContain(commentBack);
        assertThat(commentBack.getLesson()).isNull();

        lesson.comments(new HashSet<>(Set.of(commentBack)));
        assertThat(lesson.getComments()).containsOnly(commentBack);
        assertThat(commentBack.getLesson()).isEqualTo(lesson);

        lesson.setComments(new HashSet<>());
        assertThat(lesson.getComments()).doesNotContain(commentBack);
        assertThat(commentBack.getLesson()).isNull();
    }

    @Test
    void userProgressTest() {
        Lesson lesson = getLessonRandomSampleGenerator();
        UserProgress userProgressBack = getUserProgressRandomSampleGenerator();

        lesson.addUserProgress(userProgressBack);
        assertThat(lesson.getUserProgresses()).containsOnly(userProgressBack);
        assertThat(userProgressBack.getLesson()).isEqualTo(lesson);

        lesson.removeUserProgress(userProgressBack);
        assertThat(lesson.getUserProgresses()).doesNotContain(userProgressBack);
        assertThat(userProgressBack.getLesson()).isNull();

        lesson.userProgresses(new HashSet<>(Set.of(userProgressBack)));
        assertThat(lesson.getUserProgresses()).containsOnly(userProgressBack);
        assertThat(userProgressBack.getLesson()).isEqualTo(lesson);

        lesson.setUserProgresses(new HashSet<>());
        assertThat(lesson.getUserProgresses()).doesNotContain(userProgressBack);
        assertThat(userProgressBack.getLesson()).isNull();
    }

    @Test
    void userVocabularyTest() {
        Lesson lesson = getLessonRandomSampleGenerator();
        UserVocabulary userVocabularyBack = getUserVocabularyRandomSampleGenerator();

        lesson.addUserVocabulary(userVocabularyBack);
        assertThat(lesson.getUserVocabularies()).containsOnly(userVocabularyBack);
        assertThat(userVocabularyBack.getLesson()).isEqualTo(lesson);

        lesson.removeUserVocabulary(userVocabularyBack);
        assertThat(lesson.getUserVocabularies()).doesNotContain(userVocabularyBack);
        assertThat(userVocabularyBack.getLesson()).isNull();

        lesson.userVocabularies(new HashSet<>(Set.of(userVocabularyBack)));
        assertThat(lesson.getUserVocabularies()).containsOnly(userVocabularyBack);
        assertThat(userVocabularyBack.getLesson()).isEqualTo(lesson);

        lesson.setUserVocabularies(new HashSet<>());
        assertThat(lesson.getUserVocabularies()).doesNotContain(userVocabularyBack);
        assertThat(userVocabularyBack.getLesson()).isNull();
    }

    @Test
    void chapterTest() {
        Lesson lesson = getLessonRandomSampleGenerator();
        Chapter chapterBack = getChapterRandomSampleGenerator();

        lesson.setChapter(chapterBack);
        assertThat(lesson.getChapter()).isEqualTo(chapterBack);

        lesson.chapter(null);
        assertThat(lesson.getChapter()).isNull();
    }
}
