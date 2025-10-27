import { IBook } from 'app/shared/model/book.model';

export interface IChapter {
  id?: number;
  title?: string;
  orderIndex?: number;
  book?: IBook | null;
}

export const defaultValue: Readonly<IChapter> = {};
