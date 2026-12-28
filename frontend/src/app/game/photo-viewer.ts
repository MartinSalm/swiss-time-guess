import { Component, computed, input, linkedSignal } from '@angular/core';
import { TranslatePipe } from '../i18n/translate.pipe';
import { Game, photoUrl } from './game-api';

@Component({
  selector: 'app-photo-viewer',
  imports: [TranslatePipe],
  template: `
    <img
      [src]="url()"
      [alt]="'photo.alt' | translate: { year: selectedYear() }"
      width="1024"
      height="1024"
    />
    <div class="years" role="group" [attr.aria-label]="'photo.years' | translate">
      @for (position of positions(); track position) {
        @let year = game().photoYears[position - 1];
        <button
          type="button"
          [disabled]="!year"
          [attr.aria-pressed]="position === selectedPosition()"
          [attr.aria-label]="year ? null : ('photo.hidden' | translate: { position: position })"
          (click)="selectedPosition.set(position)"
        >
          {{ year ?? '?' }}
        </button>
      }
    </div>
  `,
  styles: `
    img {
      display: block;
      width: 100%;
      height: auto;
      aspect-ratio: 1;
      border-radius: 6px 6px 0 0;
      background: var(--border);
    }

    .years {
      display: grid;
      grid-template-columns: repeat(6, 1fr);
    }

    button {
      padding: 0;
      border-width: 4px 0 0;
      border-color: var(--border);
      border-radius: 0;
      font-variant-numeric: tabular-nums;

      &[aria-pressed='true'] {
        border-color: var(--marker);
        font-weight: 700;
      }
    }
  `,
})
export class PhotoViewer {
  readonly game = input.required<Game>();

  protected readonly positions = computed(() =>
    Array.from({ length: this.game().maxAttempts }, (_, index) => index + 1),
  );
  protected readonly selectedPosition = linkedSignal(() => this.game().photoYears.length);
  protected readonly selectedYear = computed(
    () => this.game().photoYears[this.selectedPosition() - 1],
  );
  protected readonly url = computed(() => photoUrl(this.game().id, this.selectedPosition()));
}
