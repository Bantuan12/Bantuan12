export interface IAppUser {
  id?: number;
  displayName?: string | null;
  avatarUrl?: string | null;
  bio?: string | null;
}

export const defaultValue: Readonly<IAppUser> = {};
