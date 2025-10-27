import { ILessonSkill } from 'app/shared/model/lesson-skill.model';

export interface IWritingExercise {
  id?: number;
  prompt?: string | null;
  wordLimit?: string | null;
  maxLength?: number | null;
  sampleAnswer?: string | null;
  lessonSkill?: ILessonSkill | null;
}

export const defaultValue: Readonly<IWritingExercise> = {};
