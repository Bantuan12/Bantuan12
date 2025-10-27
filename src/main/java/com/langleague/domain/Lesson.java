package com.langleague.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Lesson.
 */
@Entity
@Table(name = "lesson")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Lesson implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 255)
    @Column(name = "title", length = 255, nullable = false)
    private String title;

    @Lob
    @Column(name = "description")
    private String description;

    @Size(max = 50)
    @Column(name = "level", length = 50)
    private String level;

    @Column(name = "estimated_minutes")
    private Integer estimatedMinutes;

    @Size(max = 255)
    @Column(name = "thumbnail", length = 255)
    private String thumbnail;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "lesson")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "lesson", "word" }, allowSetters = true)
    private Set<LessonWord> lessonWords = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "lesson")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(
        value = { "listeningExercises", "speakingExercises", "readingExercises", "writingExercises", "lesson", "skill" },
        allowSetters = true
    )
    private Set<LessonSkill> lessonSkills = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "lesson")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "lesson" }, allowSetters = true)
    private Set<MediaFile> mediaFiles = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "lesson")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "appUser", "lesson" }, allowSetters = true)
    private Set<Comment> comments = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "lesson")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "appUser", "lesson" }, allowSetters = true)
    private Set<UserProgress> userProgresses = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "lesson")
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    @JsonIgnoreProperties(value = { "appUser", "lesson", "word" }, allowSetters = true)
    private Set<UserVocabulary> userVocabularies = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "lessons", "book" }, allowSetters = true)
    private Chapter chapter;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Lesson id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return this.title;
    }

    public Lesson title(String title) {
        this.setTitle(title);
        return this;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return this.description;
    }

    public Lesson description(String description) {
        this.setDescription(description);
        return this;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLevel() {
        return this.level;
    }

    public Lesson level(String level) {
        this.setLevel(level);
        return this;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public Integer getEstimatedMinutes() {
        return this.estimatedMinutes;
    }

    public Lesson estimatedMinutes(Integer estimatedMinutes) {
        this.setEstimatedMinutes(estimatedMinutes);
        return this;
    }

    public void setEstimatedMinutes(Integer estimatedMinutes) {
        this.estimatedMinutes = estimatedMinutes;
    }

    public String getThumbnail() {
        return this.thumbnail;
    }

    public Lesson thumbnail(String thumbnail) {
        this.setThumbnail(thumbnail);
        return this;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public Set<LessonWord> getLessonWords() {
        return this.lessonWords;
    }

    public void setLessonWords(Set<LessonWord> lessonWords) {
        if (this.lessonWords != null) {
            this.lessonWords.forEach(i -> i.setLesson(null));
        }
        if (lessonWords != null) {
            lessonWords.forEach(i -> i.setLesson(this));
        }
        this.lessonWords = lessonWords;
    }

    public Lesson lessonWords(Set<LessonWord> lessonWords) {
        this.setLessonWords(lessonWords);
        return this;
    }

    public Lesson addLessonWord(LessonWord lessonWord) {
        this.lessonWords.add(lessonWord);
        lessonWord.setLesson(this);
        return this;
    }

    public Lesson removeLessonWord(LessonWord lessonWord) {
        this.lessonWords.remove(lessonWord);
        lessonWord.setLesson(null);
        return this;
    }

    public Set<LessonSkill> getLessonSkills() {
        return this.lessonSkills;
    }

    public void setLessonSkills(Set<LessonSkill> lessonSkills) {
        if (this.lessonSkills != null) {
            this.lessonSkills.forEach(i -> i.setLesson(null));
        }
        if (lessonSkills != null) {
            lessonSkills.forEach(i -> i.setLesson(this));
        }
        this.lessonSkills = lessonSkills;
    }

    public Lesson lessonSkills(Set<LessonSkill> lessonSkills) {
        this.setLessonSkills(lessonSkills);
        return this;
    }

    public Lesson addLessonSkill(LessonSkill lessonSkill) {
        this.lessonSkills.add(lessonSkill);
        lessonSkill.setLesson(this);
        return this;
    }

    public Lesson removeLessonSkill(LessonSkill lessonSkill) {
        this.lessonSkills.remove(lessonSkill);
        lessonSkill.setLesson(null);
        return this;
    }

    public Set<MediaFile> getMediaFiles() {
        return this.mediaFiles;
    }

    public void setMediaFiles(Set<MediaFile> mediaFiles) {
        if (this.mediaFiles != null) {
            this.mediaFiles.forEach(i -> i.setLesson(null));
        }
        if (mediaFiles != null) {
            mediaFiles.forEach(i -> i.setLesson(this));
        }
        this.mediaFiles = mediaFiles;
    }

    public Lesson mediaFiles(Set<MediaFile> mediaFiles) {
        this.setMediaFiles(mediaFiles);
        return this;
    }

    public Lesson addMediaFile(MediaFile mediaFile) {
        this.mediaFiles.add(mediaFile);
        mediaFile.setLesson(this);
        return this;
    }

    public Lesson removeMediaFile(MediaFile mediaFile) {
        this.mediaFiles.remove(mediaFile);
        mediaFile.setLesson(null);
        return this;
    }

    public Set<Comment> getComments() {
        return this.comments;
    }

    public void setComments(Set<Comment> comments) {
        if (this.comments != null) {
            this.comments.forEach(i -> i.setLesson(null));
        }
        if (comments != null) {
            comments.forEach(i -> i.setLesson(this));
        }
        this.comments = comments;
    }

    public Lesson comments(Set<Comment> comments) {
        this.setComments(comments);
        return this;
    }

    public Lesson addComment(Comment comment) {
        this.comments.add(comment);
        comment.setLesson(this);
        return this;
    }

    public Lesson removeComment(Comment comment) {
        this.comments.remove(comment);
        comment.setLesson(null);
        return this;
    }

    public Set<UserProgress> getUserProgresses() {
        return this.userProgresses;
    }

    public void setUserProgresses(Set<UserProgress> userProgresses) {
        if (this.userProgresses != null) {
            this.userProgresses.forEach(i -> i.setLesson(null));
        }
        if (userProgresses != null) {
            userProgresses.forEach(i -> i.setLesson(this));
        }
        this.userProgresses = userProgresses;
    }

    public Lesson userProgresses(Set<UserProgress> userProgresses) {
        this.setUserProgresses(userProgresses);
        return this;
    }

    public Lesson addUserProgress(UserProgress userProgress) {
        this.userProgresses.add(userProgress);
        userProgress.setLesson(this);
        return this;
    }

    public Lesson removeUserProgress(UserProgress userProgress) {
        this.userProgresses.remove(userProgress);
        userProgress.setLesson(null);
        return this;
    }

    public Set<UserVocabulary> getUserVocabularies() {
        return this.userVocabularies;
    }

    public void setUserVocabularies(Set<UserVocabulary> userVocabularies) {
        if (this.userVocabularies != null) {
            this.userVocabularies.forEach(i -> i.setLesson(null));
        }
        if (userVocabularies != null) {
            userVocabularies.forEach(i -> i.setLesson(this));
        }
        this.userVocabularies = userVocabularies;
    }

    public Lesson userVocabularies(Set<UserVocabulary> userVocabularies) {
        this.setUserVocabularies(userVocabularies);
        return this;
    }

    public Lesson addUserVocabulary(UserVocabulary userVocabulary) {
        this.userVocabularies.add(userVocabulary);
        userVocabulary.setLesson(this);
        return this;
    }

    public Lesson removeUserVocabulary(UserVocabulary userVocabulary) {
        this.userVocabularies.remove(userVocabulary);
        userVocabulary.setLesson(null);
        return this;
    }

    public Chapter getChapter() {
        return this.chapter;
    }

    public void setChapter(Chapter chapter) {
        this.chapter = chapter;
    }

    public Lesson chapter(Chapter chapter) {
        this.setChapter(chapter);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Lesson)) {
            return false;
        }
        return getId() != null && getId().equals(((Lesson) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Lesson{" +
            "id=" + getId() +
            ", title='" + getTitle() + "'" +
            ", description='" + getDescription() + "'" +
            ", level='" + getLevel() + "'" +
            ", estimatedMinutes=" + getEstimatedMinutes() +
            ", thumbnail='" + getThumbnail() + "'" +
            "}";
    }
}
