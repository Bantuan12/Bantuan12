import { ILesson } from 'app/shared/model/lesson.model';

export interface IMediaFile {
  id?: number;
  fileName?: string | null;
  fileType?: string | null;
  url?: string | null;
  lesson?: ILesson | null;
}

export const defaultValue: Readonly<IMediaFile> = {};
