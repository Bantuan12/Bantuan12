import dayjs from 'dayjs';
import { IAppUser } from 'app/shared/model/app-user.model';
import { ILesson } from 'app/shared/model/lesson.model';
import { IWord } from 'app/shared/model/word.model';

export interface IUserVocabulary {
  id?: number;
  remembered?: boolean | null;
  isMemorized?: boolean | null;
  lastReviewed?: dayjs.Dayjs | null;
  appUser?: IAppUser | null;
  lesson?: ILesson | null;
  word?: IWord | null;
}

export const defaultValue: Readonly<IUserVocabulary> = {
  remembered: false,
  isMemorized: false,
};
