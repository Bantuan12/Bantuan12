import { ILesson } from 'app/shared/model/lesson.model';
import { IWord } from 'app/shared/model/word.model';

export interface ILessonWord {
  id?: number;
  lesson?: ILesson | null;
  word?: IWord | null;
}

export const defaultValue: Readonly<ILessonWord> = {};
