import { Component, input } from '@angular/core';
import { TranslatePipe } from '../i18n/translate.pipe';
import { LeaderboardEntry } from './game-api';

const MAX_ATTEMPTS = 6;

@Component({
  selector: 'app-leaderboard',
  imports: [TranslatePipe],
  template: `
    <h2>{{ 'leaderboard.title' | translate }}</h2>
    @if (entries().length === 0) {
      <p>{{ 'leaderboard.empty' | translate }}</p>
    } @else {
      <table>
        <thead>
          <tr>
            <th scope="col">{{ 'leaderboard.player' | translate }}</th>
            <th scope="col" class="number">{{ 'leaderboard.result' | translate }}</th>
            <th scope="col" class="number">{{ 'leaderboard.time' | translate }}</th>
          </tr>
        </thead>
        <tbody>
          @for (entry of entries(); track $index) {
            <tr>
              <td>
                {{ entry.nickname }}
                @if (entry.lutteSuisseChampion) {
                  <span
                    class="champion"
                    role="img"
                    [title]="'leaderboard.champion' | translate"
                    [attr.aria-label]="'leaderboard.champion' | translate"
                    >🌿</span
                  >
                }
              </td>
              <td class="number">
                {{
                  entry.won ? entry.attempts + '/' + maxAttempts : entry.closestDistanceKm + ' km'
                }}
              </td>
              <td class="number">{{ formatDuration(entry.durationSeconds) }}</td>
            </tr>
          }
        </tbody>
      </table>
    }
  `,
  styles: `
    h2 {
      margin: 0 0 8px;
      font-size: 1rem;
    }

    p {
      margin: 0;
      color: var(--muted);
    }

    table {
      width: 100%;
      border-collapse: collapse;
    }

    th {
      color: var(--muted);
      font-size: 0.85rem;
      font-weight: 400;
      text-align: left;
    }

    td {
      padding: 6px 0;
      border-top: 1px solid var(--border);
      overflow-wrap: anywhere;
    }

    .champion {
      margin-left: 4px;
      cursor: help;
    }

    .number {
      padding-left: 16px;
      font-variant-numeric: tabular-nums;
      text-align: right;
      white-space: nowrap;
    }
  `,
})
export class Leaderboard {
  readonly entries = input.required<LeaderboardEntry[]>();

  protected readonly maxAttempts = MAX_ATTEMPTS;

  protected formatDuration(totalSeconds: number): string {
    const minutes = Math.floor(totalSeconds / 60);
    const seconds = totalSeconds % 60;
    return `${minutes}:${seconds.toString().padStart(2, '0')}`;
  }
}
