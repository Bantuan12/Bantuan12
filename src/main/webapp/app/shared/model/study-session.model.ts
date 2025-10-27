import dayjs from 'dayjs';
import { IAppUser } from 'app/shared/model/app-user.model';

export interface IStudySession {
  id?: number;
  startAt?: dayjs.Dayjs | null;
  endAt?: dayjs.Dayjs | null;
  durationMinutes?: number | null;
  appUser?: IAppUser | null;
}

export const defaultValue: Readonly<IStudySession> = {};
