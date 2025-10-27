package com.langleague.domain;

import static com.langleague.domain.LessonSkillTestSamples.*;
import static com.langleague.domain.LessonTestSamples.*;
import static com.langleague.domain.ListeningExerciseTestSamples.*;
import static com.langleague.domain.ReadingExerciseTestSamples.*;
import static com.langleague.domain.SkillTestSamples.*;
import static com.langleague.domain.SpeakingExerciseTestSamples.*;
import static com.langleague.domain.WritingExerciseTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LessonSkillTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LessonSkill.class);
        LessonSkill lessonSkill1 = getLessonSkillSample1();
        LessonSkill lessonSkill2 = new LessonSkill();
        assertThat(lessonSkill1).isNotEqualTo(lessonSkill2);

        lessonSkill2.setId(lessonSkill1.getId());
        assertThat(lessonSkill1).isEqualTo(lessonSkill2);

        lessonSkill2 = getLessonSkillSample2();
        assertThat(lessonSkill1).isNotEqualTo(lessonSkill2);
    }

    @Test
    void listeningExerciseTest() {
        LessonSkill lessonSkill = getLessonSkillRandomSampleGenerator();
        ListeningExercise listeningExerciseBack = getListeningExerciseRandomSampleGenerator();

        lessonSkill.addListeningExercise(listeningExerciseBack);
        assertThat(lessonSkill.getListeningExercises()).containsOnly(listeningExerciseBack);
        assertThat(listeningExerciseBack.getLessonSkill()).isEqualTo(lessonSkill);

        lessonSkill.removeListeningExercise(listeningExerciseBack);
        assertThat(lessonSkill.getListeningExercises()).doesNotContain(listeningExerciseBack);
        assertThat(listeningExerciseBack.getLessonSkill()).isNull();

        lessonSkill.listeningExercises(new HashSet<>(Set.of(listeningExerciseBack)));
        assertThat(lessonSkill.getListeningExercises()).containsOnly(listeningExerciseBack);
        assertThat(listeningExerciseBack.getLessonSkill()).isEqualTo(lessonSkill);

        lessonSkill.setListeningExercises(new HashSet<>());
        assertThat(lessonSkill.getListeningExercises()).doesNotContain(listeningExerciseBack);
        assertThat(listeningExerciseBack.getLessonSkill()).isNull();
    }

    @Test
    void speakingExerciseTest() {
        LessonSkill lessonSkill = getLessonSkillRandomSampleGenerator();
        SpeakingExercise speakingExerciseBack = getSpeakingExerciseRandomSampleGenerator();

        lessonSkill.addSpeakingExercise(speakingExerciseBack);
        assertThat(lessonSkill.getSpeakingExercises()).containsOnly(speakingExerciseBack);
        assertThat(speakingExerciseBack.getLessonSkill()).isEqualTo(lessonSkill);

        lessonSkill.removeSpeakingExercise(speakingExerciseBack);
        assertThat(lessonSkill.getSpeakingExercises()).doesNotContain(speakingExerciseBack);
        assertThat(speakingExerciseBack.getLessonSkill()).isNull();

        lessonSkill.speakingExercises(new HashSet<>(Set.of(speakingExerciseBack)));
        assertThat(lessonSkill.getSpeakingExercises()).containsOnly(speakingExerciseBack);
        assertThat(speakingExerciseBack.getLessonSkill()).isEqualTo(lessonSkill);

        lessonSkill.setSpeakingExercises(new HashSet<>());
        assertThat(lessonSkill.getSpeakingExercises()).doesNotContain(speakingExerciseBack);
        assertThat(speakingExerciseBack.getLessonSkill()).isNull();
    }

    @Test
    void readingExerciseTest() {
        LessonSkill lessonSkill = getLessonSkillRandomSampleGenerator();
        ReadingExercise readingExerciseBack = getReadingExerciseRandomSampleGenerator();

        lessonSkill.addReadingExercise(readingExerciseBack);
        assertThat(lessonSkill.getReadingExercises()).containsOnly(readingExerciseBack);
        assertThat(readingExerciseBack.getLessonSkill()).isEqualTo(lessonSkill);

        lessonSkill.removeReadingExercise(readingExerciseBack);
        assertThat(lessonSkill.getReadingExercises()).doesNotContain(readingExerciseBack);
        assertThat(readingExerciseBack.getLessonSkill()).isNull();

        lessonSkill.readingExercises(new HashSet<>(Set.of(readingExerciseBack)));
        assertThat(lessonSkill.getReadingExercises()).containsOnly(readingExerciseBack);
        assertThat(readingExerciseBack.getLessonSkill()).isEqualTo(lessonSkill);

        lessonSkill.setReadingExercises(new HashSet<>());
        assertThat(lessonSkill.getReadingExercises()).doesNotContain(readingExerciseBack);
        assertThat(readingExerciseBack.getLessonSkill()).isNull();
    }

    @Test
    void writingExerciseTest() {
        LessonSkill lessonSkill = getLessonSkillRandomSampleGenerator();
        WritingExercise writingExerciseBack = getWritingExerciseRandomSampleGenerator();

        lessonSkill.addWritingExercise(writingExerciseBack);
        assertThat(lessonSkill.getWritingExercises()).containsOnly(writingExerciseBack);
        assertThat(writingExerciseBack.getLessonSkill()).isEqualTo(lessonSkill);

        lessonSkill.removeWritingExercise(writingExerciseBack);
        assertThat(lessonSkill.getWritingExercises()).doesNotContain(writingExerciseBack);
        assertThat(writingExerciseBack.getLessonSkill()).isNull();

        lessonSkill.writingExercises(new HashSet<>(Set.of(writingExerciseBack)));
        assertThat(lessonSkill.getWritingExercises()).containsOnly(writingExerciseBack);
        assertThat(writingExerciseBack.getLessonSkill()).isEqualTo(lessonSkill);

        lessonSkill.setWritingExercises(new HashSet<>());
        assertThat(lessonSkill.getWritingExercises()).doesNotContain(writingExerciseBack);
        assertThat(writingExerciseBack.getLessonSkill()).isNull();
    }

    @Test
    void lessonTest() {
        LessonSkill lessonSkill = getLessonSkillRandomSampleGenerator();
        Lesson lessonBack = getLessonRandomSampleGenerator();

        lessonSkill.setLesson(lessonBack);
        assertThat(lessonSkill.getLesson()).isEqualTo(lessonBack);

        lessonSkill.lesson(null);
        assertThat(lessonSkill.getLesson()).isNull();
    }

    @Test
    void skillTest() {
        LessonSkill lessonSkill = getLessonSkillRandomSampleGenerator();
        Skill skillBack = getSkillRandomSampleGenerator();

        lessonSkill.setSkill(skillBack);
        assertThat(lessonSkill.getSkill()).isEqualTo(skillBack);

        lessonSkill.skill(null);
        assertThat(lessonSkill.getSkill()).isNull();
    }
}
