import appUser from 'app/entities/app-user/app-user.reducer';
import book from 'app/entities/book/book.reducer';
import chapter from 'app/entities/chapter/chapter.reducer';
import lesson from 'app/entities/lesson/lesson.reducer';
import word from 'app/entities/word/word.reducer';
import wordExample from 'app/entities/word-example/word-example.reducer';
import wordRelation from 'app/entities/word-relation/word-relation.reducer';
import lessonWord from 'app/entities/lesson-word/lesson-word.reducer';
import skill from 'app/entities/skill/skill.reducer';
import lessonSkill from 'app/entities/lesson-skill/lesson-skill.reducer';
import listeningExercise from 'app/entities/listening-exercise/listening-exercise.reducer';
import speakingExercise from 'app/entities/speaking-exercise/speaking-exercise.reducer';
import readingExercise from 'app/entities/reading-exercise/reading-exercise.reducer';
import writingExercise from 'app/entities/writing-exercise/writing-exercise.reducer';
import mediaFile from 'app/entities/media-file/media-file.reducer';
import comment from 'app/entities/comment/comment.reducer';
import exerciseResult from 'app/entities/exercise-result/exercise-result.reducer';
import userProgress from 'app/entities/user-progress/user-progress.reducer';
import userVocabulary from 'app/entities/user-vocabulary/user-vocabulary.reducer';
import achievement from 'app/entities/achievement/achievement.reducer';
import userAchievement from 'app/entities/user-achievement/user-achievement.reducer';
import learningStreak from 'app/entities/learning-streak/learning-streak.reducer';
import studySession from 'app/entities/study-session/study-session.reducer';
import streakIcon from 'app/entities/streak-icon/streak-icon.reducer';
import streakMilestone from 'app/entities/streak-milestone/streak-milestone.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  appUser,
  book,
  chapter,
  lesson,
  word,
  wordExample,
  wordRelation,
  lessonWord,
  skill,
  lessonSkill,
  listeningExercise,
  speakingExercise,
  readingExercise,
  writingExercise,
  mediaFile,
  comment,
  exerciseResult,
  userProgress,
  userVocabulary,
  achievement,
  userAchievement,
  learningStreak,
  studySession,
  streakIcon,
  streakMilestone,
  /* jhipster-needle-add-reducer-combine - JHipster will add reducer here */
};

export default entitiesReducers;
