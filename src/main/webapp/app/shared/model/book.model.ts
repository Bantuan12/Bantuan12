export interface IBook {
  id?: number;
  title?: string;
  level?: string | null;
  description?: string | null;
  thumbnail?: string | null;
}

export const defaultValue: Readonly<IBook> = {};
