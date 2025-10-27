import dayjs from 'dayjs';
import { IAppUser } from 'app/shared/model/app-user.model';
import { ILesson } from 'app/shared/model/lesson.model';

export interface IComment {
  id?: number;
  content?: string | null;
  createdAt?: dayjs.Dayjs | null;
  appUser?: IAppUser | null;
  lesson?: ILesson | null;
}

export const defaultValue: Readonly<IComment> = {};
