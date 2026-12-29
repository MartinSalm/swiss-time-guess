import { Component, input } from '@angular/core';
import { PlaceNamePipe } from '../i18n/place-name.pipe';
import { TranslatePipe } from '../i18n/translate.pipe';
import { TranslationKey } from '../i18n/translations';
import { Direction, Guess } from './game-api';

const ARROWS: Record<Direction, string> = {
  NORTH: '↑',
  NORTH_EAST: '↗',
  EAST: '→',
  SOUTH_EAST: '↘',
  SOUTH: '↓',
  SOUTH_WEST: '↙',
  WEST: '←',
  NORTH_WEST: '↖',
};

@Component({
  selector: 'app-guess-list',
  imports: [TranslatePipe, PlaceNamePipe],
  template: `
    <ol [attr.aria-label]="'guesses.label' | translate" aria-live="polite">
      @for (guess of guesses(); track guess.place.id) {
        <li [class.correct]="guess.correct">
          <span class="name">{{ guess.place.name | placeName }}</span>
          @if (guess.direction; as direction) {
            <span class="distance">{{ guess.distanceKm }} km</span>
            <span class="arrow" aria-hidden="true">{{ arrows[direction] }}</span>
            <span class="visually-hidden">{{ directionKey(direction) | translate }}</span>
          } @else {
            <span>{{ 'guesses.found' | translate }}</span>
          }
        </li>
      }
    </ol>
  `,
  styles: `
    ol {
      margin: 0;
      padding: 0;
      list-style: none;
    }

    li {
      display: flex;
      align-items: center;
      gap: 12px;
      min-height: 44px;
      border-bottom: 1px solid var(--border);
    }

    .name {
      flex: 1;
    }

    .distance {
      font-variant-numeric: tabular-nums;
    }

    .arrow {
      width: 1.5rem;
      color: var(--marker);
      font-size: 1.4rem;
      text-align: center;
    }

    .correct {
      color: var(--accent);
      font-weight: 700;
    }
  `,
})
export class GuessList {
  readonly guesses = input.required<Guess[]>();

  protected readonly arrows = ARROWS;

  protected directionKey(direction: Direction): TranslationKey {
    return `directions.${direction}`;
  }
}
