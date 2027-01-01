import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export type Direction =
  'NORTH' | 'NORTH_EAST' | 'EAST' | 'SOUTH_EAST' | 'SOUTH' | 'SOUTH_WEST' | 'WEST' | 'NORTH_WEST';

export interface Place {
  id: number;
  name: string;
}

export interface Guess {
  place: Place;
  correct: boolean;
  distanceKm: number;
  direction: Direction | null;
}

export interface Game {
  id: string;
  challengeDate: string;
  status: 'IN_PROGRESS' | 'WON' | 'LOST';
  maxAttempts: number;
  photoYears: number[];
  guesses: Guess[];
  answer: Place | null;
  nickname: string | null;
}

export interface LeaderboardEntry {
  nickname: string;
  won: boolean;
  attempts: number;
  closestDistanceKm: number;
  durationSeconds: number;
  lutteSuisseChampion: boolean;
}

@Injectable({ providedIn: 'root' })
export class GameApi {
  private readonly http = inject(HttpClient);

  today(): Observable<{ date: string }> {
    return this.http.get<{ date: string }>('api/challenges/today');
  }

  places(): Observable<Place[]> {
    return this.http.get<Place[]>('api/places');
  }

  start(): Observable<Game> {
    return this.http.post<Game>('api/games', null);
  }

  find(gameId: string): Observable<Game> {
    return this.http.get<Game>(`api/games/${gameId}`);
  }

  guess(gameId: string, placeId: number): Observable<Game> {
    return this.http.post<Game>(`api/games/${gameId}/guesses`, { placeId });
  }

  publishScore(gameId: string, nickname: string): Observable<Game> {
    return this.http.put<Game>(`api/games/${gameId}/score`, {
      nickname,
      lutteSuisseChampion: isLutteSuisseChampion(),
    });
  }

  leaderboard(challengeDate: string): Observable<LeaderboardEntry[]> {
    return this.http.get<LeaderboardEntry[]>(`api/challenges/${challengeDate}/leaderboard`);
  }
}

// Lutte suisse runs on the same domain and stores this key when the player wins the final bout.
function isLutteSuisseChampion(): boolean {
  try {
    return localStorage.getItem('lutte-suisse-crowned') === 'yes';
  } catch {
    return false;
  }
}

export function photoUrl(gameId: string, position: number): string {
  return `api/games/${gameId}/photos/${position}`;
}
