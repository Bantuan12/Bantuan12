export interface IStreakIcon {
  id?: number;
  level?: string | null;
  minDays?: number | null;
  iconPath?: string | null;
  description?: string | null;
}

export const defaultValue: Readonly<IStreakIcon> = {};
