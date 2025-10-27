import { ILesson } from 'app/shared/model/lesson.model';
import { ISkill } from 'app/shared/model/skill.model';

export interface ILessonSkill {
  id?: number;
  exerciseType?: string | null;
  has?: string | null;
  lesson?: ILesson | null;
  skill?: ISkill | null;
}

export const defaultValue: Readonly<ILessonSkill> = {};
