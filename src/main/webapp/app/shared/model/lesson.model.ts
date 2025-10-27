import { IChapter } from 'app/shared/model/chapter.model';

export interface ILesson {
  id?: number;
  title?: string;
  description?: string | null;
  level?: string | null;
  estimatedMinutes?: number | null;
  thumbnail?: string | null;
  chapter?: IChapter | null;
}

export const defaultValue: Readonly<ILesson> = {};
