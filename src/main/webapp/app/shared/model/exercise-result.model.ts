import dayjs from 'dayjs';
import { IAppUser } from 'app/shared/model/app-user.model';
import { ISkill } from 'app/shared/model/skill.model';

export interface IExerciseResult {
  id?: number;
  exerciseType?: string | null;
  score?: number | null;
  answer?: string | null;
  audioPath?: string | null;
  submittedAt?: dayjs.Dayjs | null;
  appUser?: IAppUser | null;
  skill?: ISkill | null;
}

export const defaultValue: Readonly<IExerciseResult> = {};
