import { ILessonSkill } from 'app/shared/model/lesson-skill.model';

export interface ISpeakingExercise {
  id?: number;
  prompt?: string | null;
  sampleAudio?: string | null;
  targetPhrase?: string | null;
  evaluationMethod?: string | null;
  lessonSkill?: ILessonSkill | null;
}

export const defaultValue: Readonly<ISpeakingExercise> = {};
