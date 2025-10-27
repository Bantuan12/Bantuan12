import { IStudySession } from 'app/shared/model/study-session.model';

export interface IStreakMilestone {
  id?: number;
  milestoneDays?: number | null;
  rewardName?: string | null;
  studySession?: IStudySession | null;
}

export const defaultValue: Readonly<IStreakMilestone> = {};
