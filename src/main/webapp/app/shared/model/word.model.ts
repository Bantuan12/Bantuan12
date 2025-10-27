export interface IWord {
  id?: number;
  text?: string;
  meaning?: string | null;
  pronunciation?: string | null;
  partOfSpeech?: string | null;
  imageUrl?: string | null;
}

export const defaultValue: Readonly<IWord> = {};
