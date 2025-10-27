package com.langleague.domain;

import static com.langleague.domain.LessonTestSamples.*;
import static com.langleague.domain.MediaFileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.langleague.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class MediaFileTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(MediaFile.class);
        MediaFile mediaFile1 = getMediaFileSample1();
        MediaFile mediaFile2 = new MediaFile();
        assertThat(mediaFile1).isNotEqualTo(mediaFile2);

        mediaFile2.setId(mediaFile1.getId());
        assertThat(mediaFile1).isEqualTo(mediaFile2);

        mediaFile2 = getMediaFileSample2();
        assertThat(mediaFile1).isNotEqualTo(mediaFile2);
    }

    @Test
    void lessonTest() {
        MediaFile mediaFile = getMediaFileRandomSampleGenerator();
        Lesson lessonBack = getLessonRandomSampleGenerator();

        mediaFile.setLesson(lessonBack);
        assertThat(mediaFile.getLesson()).isEqualTo(lessonBack);

        mediaFile.lesson(null);
        assertThat(mediaFile.getLesson()).isNull();
    }
}
