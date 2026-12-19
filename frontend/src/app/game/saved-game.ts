const STORAGE_KEY = 'swiss-time-guess.game';

interface SavedGame {
  gameId: string;
  challengeDate: string;
}

export function saveGame(savedGame: SavedGame): void {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(savedGame));
}

export function findSavedGameId(challengeDate: string): string | null {
  const storedValue = localStorage.getItem(STORAGE_KEY);
  if (!storedValue) {
    return null;
  }
  const savedGame = JSON.parse(storedValue) as SavedGame;
  return savedGame.challengeDate === challengeDate ? savedGame.gameId : null;
}
