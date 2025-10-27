import { RelationType } from 'app/shared/model/enumerations/relation-type.model';

export interface IWordRelation {
  id?: number;
  relationType?: keyof typeof RelationType | null;
  description?: string | null;
}

export const defaultValue: Readonly<IWordRelation> = {};
