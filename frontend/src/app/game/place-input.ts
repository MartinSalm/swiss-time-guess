import { Component, computed, inject, input, output, signal } from '@angular/core';
import { PlaceNamePipe } from '../i18n/place-name.pipe';
import { TranslatePipe } from '../i18n/translate.pipe';
import { TranslationService } from '../i18n/translation.service';
import { Place } from './game-api';

const MAX_SUGGESTIONS = 8;

@Component({
  selector: 'app-place-input',
  imports: [TranslatePipe, PlaceNamePipe],
  template: `
    <form (submit)="submit($event)">
      <label class="visually-hidden" for="place">{{ 'place.question' | translate }}</label>
      <div class="field">
        <input
          id="place"
          type="text"
          role="combobox"
          autocomplete="off"
          [placeholder]="'place.question' | translate"
          aria-controls="place-suggestions"
          aria-autocomplete="list"
          [attr.aria-expanded]="suggestions().length > 0"
          [attr.aria-activedescendant]="
            suggestions().length > 0 ? 'suggestion-' + activeIndex() : null
          "
          [value]="query()"
          (input)="search($any($event.target).value)"
          (keydown)="navigate($event)"
          (blur)="open.set(false)"
        />
        <ul id="place-suggestions" role="listbox" [hidden]="suggestions().length === 0">
          @for (place of suggestions(); track place.id; let index = $index) {
            <li
              role="option"
              [id]="'suggestion-' + index"
              [attr.aria-selected]="index === activeIndex()"
              (mousedown)="$event.preventDefault()"
              (click)="choose(place)"
            >
              {{ place.name | placeName }}
            </li>
          }
        </ul>
      </div>
      <button class="primary" type="submit" [disabled]="!selectedPlace() || disabled()">
        {{ 'place.guess' | translate }}
      </button>
    </form>
  `,
  styles: `
    form {
      display: flex;
      gap: 8px;
    }

    .field {
      position: relative;
      flex: 1;
    }

    ul {
      position: absolute;
      z-index: 1;
      top: calc(100% + 4px);
      left: 0;
      right: 0;
      margin: 0;
      padding: 4px;
      border: 1px solid var(--border);
      border-radius: 6px;
      background: var(--surface);
      box-shadow: 0 8px 24px rgb(0 0 0 / 18%);
      list-style: none;
    }

    li {
      padding: 9px 10px;
      border-radius: 4px;
      cursor: pointer;

      &:hover,
      &[aria-selected='true'] {
        background: var(--accent);
        color: var(--on-accent);
      }
    }
  `,
})
export class PlaceInput {
  readonly places = input.required<Place[]>();
  readonly disabled = input(false);
  readonly guessed = output<Place>();

  private readonly translation = inject(TranslationService);

  protected readonly query = signal('');
  protected readonly open = signal(false);
  protected readonly activeIndex = signal(0);

  protected readonly selectedPlace = computed(() =>
    this.places().find((place) => normalize(this.displayedName(place)) === normalize(this.query())),
  );

  protected readonly suggestions = computed(() => {
    const searchedText = normalize(this.query());
    if (!this.open() || !searchedText) {
      return [];
    }
    const matches = this.places().filter((place) =>
      normalize(this.displayedName(place)).includes(searchedText),
    );
    const startsWithText = (place: Place) =>
      normalize(this.displayedName(place)).startsWith(searchedText);
    return [
      ...matches.filter(startsWithText),
      ...matches.filter((place) => !startsWithText(place)),
    ].slice(0, MAX_SUGGESTIONS);
  });

  protected search(text: string): void {
    this.query.set(text);
    this.activeIndex.set(0);
    this.open.set(true);
  }

  protected choose(place: Place): void {
    this.query.set(this.displayedName(place));
    this.open.set(false);
  }

  protected navigate(event: KeyboardEvent): void {
    const suggestions = this.suggestions();
    if (suggestions.length === 0) {
      return;
    }
    switch (event.key) {
      case 'ArrowDown':
        this.activeIndex.update((index) => (index + 1) % suggestions.length);
        break;
      case 'ArrowUp':
        this.activeIndex.update((index) => (index - 1 + suggestions.length) % suggestions.length);
        break;
      case 'Enter':
        this.choose(suggestions[this.activeIndex()]);
        break;
      case 'Escape':
        this.open.set(false);
        break;
      default:
        return;
    }
    event.preventDefault();
  }

  private displayedName(place: Place): string {
    return this.translation.placeName(place.name);
  }

  protected submit(event: Event): void {
    event.preventDefault();
    const place = this.selectedPlace();
    if (!place || this.disabled()) {
      return;
    }
    this.guessed.emit(place);
    this.query.set('');
    this.open.set(false);
  }
}

function normalize(text: string): string {
  return text
    .normalize('NFD')
    .replace(/\p{Diacritic}/gu, '')
    .trim()
    .toLowerCase();
}
