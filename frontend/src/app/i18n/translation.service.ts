import { DOCUMENT, effect, inject, Injectable, signal } from '@angular/core';
import { de } from './de';
import { en } from './en';
import { fr } from './fr';
import { it } from './it';
import { PLACE_NAMES } from './place-names';
import { TranslationKey, TranslationParams, Translations } from './translations';

export type Language = 'fr' | 'en' | 'de' | 'it';

export const LANGUAGES: { code: Language; name: string }[] = [
  { code: 'fr', name: 'Français' },
  { code: 'en', name: 'English' },
  { code: 'de', name: 'Deutsch' },
  { code: 'it', name: 'Italiano' },
];

const DICTIONARIES: Record<Language, Translations> = { fr, en, de, it };
const DEFAULT_LANGUAGE: Language = 'en';
const STORAGE_KEY = 'language';

@Injectable({ providedIn: 'root' })
export class TranslationService {
  readonly language = signal<Language>(preferredLanguage());

  constructor() {
    const document = inject(DOCUMENT);
    effect(() => {
      document.documentElement.lang = this.language();
    });
  }

  selectLanguage(language: Language): void {
    this.language.set(language);
    try {
      localStorage.setItem(STORAGE_KEY, language);
    } catch {
      // Storage can be unavailable (private mode): the choice then lasts until the page is reloaded.
    }
  }

  translate(key: TranslationKey, params: TranslationParams = {}): string {
    const text = key
      .split('.')
      .reduce<unknown>(
        (node, part) => (node as Record<string, unknown>)[part],
        DICTIONARIES[this.language()],
      ) as string;
    return text.replace(/\{(\w+)\}/g, (placeholder, name: string) =>
      name in params ? String(params[name]) : placeholder,
    );
  }

  placeName(localName: string): string {
    return PLACE_NAMES[localName]?.[this.language()] ?? localName;
  }
}

function preferredLanguage(): Language {
  try {
    const storedLanguage = localStorage.getItem(STORAGE_KEY);
    if (isLanguage(storedLanguage)) {
      return storedLanguage;
    }
  } catch {
    // Storage unavailable: fall back to the browser language.
  }
  const browserLanguage = navigator.language.slice(0, 2);
  return isLanguage(browserLanguage) ? browserLanguage : DEFAULT_LANGUAGE;
}

function isLanguage(value: string | null): value is Language {
  return LANGUAGES.some((language) => language.code === value);
}
