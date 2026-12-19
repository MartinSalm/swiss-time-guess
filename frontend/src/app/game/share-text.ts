import { Game, Guess } from './game-api';

export function shareText(game: Game, siteUrl: string): string {
  const score = game.status === 'WON' ? game.guesses.length : 'X';
  const squares = game.guesses.map(toSquare).join('');
  return `Swiss Time Guess ${game.challengeDate} ${score}/${game.maxAttempts}\n${squares}\n${siteUrl}`;
}

function toSquare(guess: Guess): string {
  if (guess.correct) {
    return '🟩';
  }
  if (guess.distanceKm <= 40) {
    return '🟨';
  }
  return guess.distanceKm <= 100 ? '🟧' : '🟥';
}
