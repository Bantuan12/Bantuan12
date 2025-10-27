import dayjs from 'dayjs';
import { IAppUser } from 'app/shared/model/app-user.model';
import { IAchievement } from 'app/shared/model/achievement.model';

export interface IUserAchievement {
  id?: number;
  awardedTo?: dayjs.Dayjs | null;
  appUser?: IAppUser | null;
  achievement?: IAchievement | null;
}

export const defaultValue: Readonly<IUserAchievement> = {};
