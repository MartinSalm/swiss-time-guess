import { Translations } from './translations';

export const de: Translations = {
  language: {
    label: 'Sprache',
  },
  footer: {
    photos: 'Luftbilder:',
  },
  intro: {
    title: 'Wo in der Schweiz wurde dieses Foto 1946 aufgenommen?',
    text: 'Du hast sechs Versuche. Nach jedem falschen Tipp erhältst du die Distanz und die Richtung zur Lösung sowie ein neueres Foto desselben Ortes.',
    start: 'Foto des Tages zeigen',
  },
  game: {
    attempt: 'Versuch {current} von {max}',
    won: 'Gefunden beim Versuch {tries} von {max}. Wähle die Jahre, um zu sehen, wie sich der Ort verändert hat.',
    lostTitle: 'Es war {place}',
    lost: 'Wähle die Jahre, um zu sehen, wie sich der Ort verändert hat. Morgen gibt es einen neuen Ort.',
    copy: 'Ergebnis kopieren',
    copied: 'Kopiert',
    nickname: 'Name in der Rangliste',
    add: 'Hinzufügen',
  },
  errors: {
    nicknameTaken: 'Dieser Name steht schon in der heutigen Rangliste. Wähle einen anderen.',
    notReady: 'Das Foto des Tages ist noch nicht bereit. Versuche es später noch einmal.',
    generic: 'Etwas ist schiefgelaufen. Lade die Seite neu, um weiterzuspielen.',
  },
  photo: {
    alt: 'Luftbild, {year}',
    years: 'Jahr des Fotos',
    hidden: 'Foto {position}, noch nicht aufgedeckt',
  },
  place: {
    question: 'Welcher Ort ist es?',
    guess: 'Raten',
  },
  guesses: {
    label: 'Deine Tipps',
    found: 'Gefunden',
  },
  directions: {
    NORTH: 'Richtung Norden',
    NORTH_EAST: 'Richtung Nordosten',
    EAST: 'Richtung Osten',
    SOUTH_EAST: 'Richtung Südosten',
    SOUTH: 'Richtung Süden',
    SOUTH_WEST: 'Richtung Südwesten',
    WEST: 'Richtung Westen',
    NORTH_WEST: 'Richtung Nordwesten',
  },
  leaderboard: {
    title: 'Rangliste des Tages',
    empty: 'Noch keine Ergebnisse.',
    player: 'Name',
    result: 'Ergebnis',
    time: 'Zeit',
    champion: 'Schwingerkönig oder Schwingerkönigin',
  },
};
