import { Component, input } from '@angular/core';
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
  template: `
    <ol aria-label="Your guesses" aria-live="polite">
      @for (guess of guesses(); track guess.place.id) {
        <li [class.correct]="guess.correct">
          <span class="name">{{ guess.place.name }}</span>
          @if (guess.direction; as direction) {
            <span class="distance">{{ guess.distanceKm }} km</span>
            <span class="arrow" aria-hidden="true">{{ arrows[direction] }}</span>
            <span class="visually-hidden">{{ describe(direction) }}</span>
          } @else {
            <span>Found</span>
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

  protected describe(direction: Direction): string {
    return `to the ${direction.toLowerCase().replace('_', '-')}`;
  }
}
