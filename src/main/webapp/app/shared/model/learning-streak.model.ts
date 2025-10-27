import dayjs from 'dayjs';
import { IAppUser } from 'app/shared/model/app-user.model';

export interface ILearningStreak {
  id?: number;
  currentStreak?: number | null;
  longestStreak?: number | null;
  lastStudyDate?: dayjs.Dayjs | null;
  iconUrl?: string | null;
  appUser?: IAppUser | null;
}

export const defaultValue: Readonly<ILearningStreak> = {};
