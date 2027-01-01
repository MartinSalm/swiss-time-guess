import { Translations } from './translations';

export const it: Translations = {
  language: {
    label: 'Lingua',
  },
  footer: {
    photos: 'Foto aeree:',
  },
  intro: {
    title: 'Dove in Svizzera è stata scattata questa foto nel 1946?',
    text: 'Hai sei tentativi. Dopo ogni risposta sbagliata ricevi la distanza e la direzione verso la soluzione, e una foto più recente dello stesso luogo.',
    start: 'Mostra la foto del giorno',
  },
  game: {
    attempt: 'Tentativo {current} di {max}',
    won: 'Trovato al tentativo {tries} di {max}. Scegli gli anni per vedere come è cambiato il luogo.',
    lostTitle: 'Era {place}',
    lost: 'Scegli gli anni per vedere come è cambiato il luogo. Domani un nuovo luogo.',
    copy: 'Copia il risultato',
    copied: 'Copiato',
    nickname: 'Nome in classifica',
    add: 'Aggiungi',
  },
  errors: {
    nicknameTaken: 'Questo nome è già nella classifica di oggi. Scegline un altro.',
    notReady: 'La foto del giorno non è ancora pronta. Riprova più tardi.',
    generic: 'Qualcosa è andato storto. Ricarica la pagina per continuare.',
  },
  photo: {
    alt: 'Foto aerea, {year}',
    years: 'Anno della foto',
    hidden: 'Foto {position}, non ancora svelata',
  },
  place: {
    question: 'Quale luogo è?',
    guess: 'Indovina',
  },
  guesses: {
    label: 'Le tue risposte',
    found: 'Trovato',
  },
  directions: {
    NORTH: 'verso nord',
    NORTH_EAST: 'verso nord-est',
    EAST: 'verso est',
    SOUTH_EAST: 'verso sud-est',
    SOUTH: 'verso sud',
    SOUTH_WEST: 'verso sud-ovest',
    WEST: 'verso ovest',
    NORTH_WEST: 'verso nord-ovest',
  },
  leaderboard: {
    title: 'Classifica del giorno',
    empty: 'Ancora nessun punteggio.',
    player: 'Giocatore',
    result: 'Risultato',
    time: 'Tempo',
    champion: 'Re o regina della lotta svizzera',
  },
};
