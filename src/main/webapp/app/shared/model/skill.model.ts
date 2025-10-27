export interface ISkill {
  id?: number;
  name?: string;
  description?: string | null;
}

export const defaultValue: Readonly<ISkill> = {};
