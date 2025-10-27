import dayjs from 'dayjs';
import { IAppUser } from 'app/shared/model/app-user.model';
import { ILesson } from 'app/shared/model/lesson.model';

export interface IUserProgress {
  id?: number;
  percent?: number | null;
  lastAccessed?: dayjs.Dayjs | null;
  appUser?: IAppUser | null;
  lesson?: ILesson | null;
}

export const defaultValue: Readonly<IUserProgress> = {};
