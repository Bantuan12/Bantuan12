import { ILessonSkill } from 'app/shared/model/lesson-skill.model';

export interface IReadingExercise {
  id?: number;
  passage?: string | null;
  question?: string | null;
  options?: string | null;
  correctAnswer?: string | null;
  lessonSkill?: ILessonSkill | null;
}

export const defaultValue: Readonly<IReadingExercise> = {};
