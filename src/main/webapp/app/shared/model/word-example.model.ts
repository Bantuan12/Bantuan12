import { IWord } from 'app/shared/model/word.model';

export interface IWordExample {
  id?: number;
  exampleText?: string | null;
  translation?: string | null;
  word?: IWord | null;
}

export const defaultValue: Readonly<IWordExample> = {};
