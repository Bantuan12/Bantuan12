import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import AppUser from './app-user';
import Book from './book';
import Chapter from './chapter';
import Lesson from './lesson';
import Word from './word';
import WordExample from './word-example';
import WordRelation from './word-relation';
import LessonWord from './lesson-word';
import Skill from './skill';
import LessonSkill from './lesson-skill';
import ListeningExercise from './listening-exercise';
import SpeakingExercise from './speaking-exercise';
import ReadingExercise from './reading-exercise';
import WritingExercise from './writing-exercise';
import MediaFile from './media-file';
import Comment from './comment';
import ExerciseResult from './exercise-result';
import UserProgress from './user-progress';
import UserVocabulary from './user-vocabulary';
import Achievement from './achievement';
import UserAchievement from './user-achievement';
import LearningStreak from './learning-streak';
import StudySession from './study-session';
import StreakIcon from './streak-icon';
import StreakMilestone from './streak-milestone';
/* jhipster-needle-add-route-import - JHipster will add routes here */

export default () => {
  return (
    <div>
      <ErrorBoundaryRoutes>
        {/* prettier-ignore */}
        <Route path="app-user/*" element={<AppUser />} />
        <Route path="book/*" element={<Book />} />
        <Route path="chapter/*" element={<Chapter />} />
        <Route path="lesson/*" element={<Lesson />} />
        <Route path="word/*" element={<Word />} />
        <Route path="word-example/*" element={<WordExample />} />
        <Route path="word-relation/*" element={<WordRelation />} />
        <Route path="lesson-word/*" element={<LessonWord />} />
        <Route path="skill/*" element={<Skill />} />
        <Route path="lesson-skill/*" element={<LessonSkill />} />
        <Route path="listening-exercise/*" element={<ListeningExercise />} />
        <Route path="speaking-exercise/*" element={<SpeakingExercise />} />
        <Route path="reading-exercise/*" element={<ReadingExercise />} />
        <Route path="writing-exercise/*" element={<WritingExercise />} />
        <Route path="media-file/*" element={<MediaFile />} />
        <Route path="comment/*" element={<Comment />} />
        <Route path="exercise-result/*" element={<ExerciseResult />} />
        <Route path="user-progress/*" element={<UserProgress />} />
        <Route path="user-vocabulary/*" element={<UserVocabulary />} />
        <Route path="achievement/*" element={<Achievement />} />
        <Route path="user-achievement/*" element={<UserAchievement />} />
        <Route path="learning-streak/*" element={<LearningStreak />} />
        <Route path="study-session/*" element={<StudySession />} />
        <Route path="streak-icon/*" element={<StreakIcon />} />
        <Route path="streak-milestone/*" element={<StreakMilestone />} />
        {/* jhipster-needle-add-route-path - JHipster will add routes here */}
      </ErrorBoundaryRoutes>
    </div>
  );
};
