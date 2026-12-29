import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { catchError, firstValueFrom, of, throwError } from 'rxjs';
import { Game, GameApi, LeaderboardEntry, Place } from './game-api';
import { PlaceNamePipe } from '../i18n/place-name.pipe';
import { TranslatePipe } from '../i18n/translate.pipe';
import { TranslationKey } from '../i18n/translations';
import { GuessList } from './guess-list';
import { Leaderboard } from './leaderboard';
import { PhotoViewer } from './photo-viewer';
import { PlaceInput } from './place-input';
import { findSavedGameId, saveGame } from './saved-game';
import { shareText } from './share-text';

@Component({
  selector: 'app-game-page',
  imports: [PhotoViewer, PlaceInput, GuessList, Leaderboard, TranslatePipe, PlaceNamePipe],
  templateUrl: './game-page.html',
  styleUrl: './game-page.scss',
})
export class GamePage implements OnInit {
  private readonly api = inject(GameApi);

  protected readonly loading = signal(true);
  protected readonly busy = signal(false);
  protected readonly errorKey = signal<TranslationKey | null>(null);
  protected readonly copied = signal(false);
  protected readonly game = signal<Game | null>(null);
  protected readonly leaderboard = signal<LeaderboardEntry[]>([]);
  private readonly places = signal<Place[]>([]);

  protected readonly guessablePlaces = computed(() => {
    const guessedIds = new Set(this.game()?.guesses.map((guess) => guess.place.id));
    return this.places().filter((place) => !guessedIds.has(place.id));
  });

  async ngOnInit(): Promise<void> {
    await this.run(async () => {
      const [{ date }, places] = await Promise.all([
        firstValueFrom(this.api.today()),
        firstValueFrom(this.api.places()),
      ]);
      this.places.set(places);
      const savedGameId = findSavedGameId(date);
      if (savedGameId) {
        await this.showGame(await this.findGame(savedGameId));
      }
      if (!this.game()) {
        this.leaderboard.set(await firstValueFrom(this.api.leaderboard(date)));
      }
    });
    this.loading.set(false);
  }

  protected async start(): Promise<void> {
    await this.run(async () => {
      const game = await firstValueFrom(this.api.start());
      saveGame({ gameId: game.id, challengeDate: game.challengeDate });
      await this.showGame(game);
    });
  }

  protected async guess(game: Game, place: Place): Promise<void> {
    await this.run(async () =>
      this.showGame(await firstValueFrom(this.api.guess(game.id, place.id))),
    );
  }

  protected async publishScore(event: Event, game: Game, nickname: string): Promise<void> {
    event.preventDefault();
    await this.run(async () =>
      this.showGame(
        await firstValueFrom(
          this.api
            .publishScore(game.id, nickname)
            .pipe(
              catchError((error: HttpErrorResponse) =>
                throwError(() => (error.status === 409 ? new NicknameTakenError() : error)),
              ),
            ),
        ),
      ),
    );
  }

  protected async share(game: Game): Promise<void> {
    await navigator.clipboard.writeText(shareText(game, document.baseURI));
    this.copied.set(true);
  }

  private async showGame(game: Game | null): Promise<void> {
    this.game.set(game);
    if (game) {
      this.leaderboard.set(await firstValueFrom(this.api.leaderboard(game.challengeDate)));
    }
  }

  private findGame(gameId: string): Promise<Game | null> {
    return firstValueFrom(
      this.api
        .find(gameId)
        .pipe(
          catchError((error: HttpErrorResponse) =>
            error.status === 404 ? of(null) : throwError(() => error),
          ),
        ),
    );
  }

  private async run(action: () => Promise<void>): Promise<void> {
    this.busy.set(true);
    this.errorKey.set(null);
    try {
      await action();
    } catch (error) {
      this.errorKey.set(describeError(error));
    } finally {
      this.busy.set(false);
    }
  }
}

class NicknameTakenError extends Error {}

function describeError(error: unknown): TranslationKey {
  if (error instanceof NicknameTakenError) {
    return 'errors.nicknameTaken';
  }
  if (error instanceof HttpErrorResponse && error.status === 503) {
    return 'errors.notReady';
  }
  return 'errors.generic';
}
