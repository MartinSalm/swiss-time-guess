import { en } from './en';

export type Translations = typeof en;

type LeafKeys<T> = {
  [K in keyof T & string]: T[K] extends string ? K : `${K}.${LeafKeys<T[K]>}`;
}[keyof T & string];

export type TranslationKey = LeafKeys<Translations>;

export type TranslationParams = Record<string, string | number>;
