import { ILessonSkill } from 'app/shared/model/lesson-skill.model';

export interface IListeningExercise {
  id?: number;
  audioPath?: string | null;
  transcript?: string | null;
  question?: string | null;
  optionA?: string | null;
  optionB?: string | null;
  optionC?: string | null;
  correctOption?: string | null;
  chart?: number | null;
  lessonSkill?: ILessonSkill | null;
}

export const defaultValue: Readonly<IListeningExercise> = {};
