import { Translations } from './translations';

export const fr: Translations = {
  language: {
    label: 'Langue',
  },
  footer: {
    photos: 'Photos aériennes :',
  },
  intro: {
    title: 'Où en Suisse cette photo a-t-elle été prise en 1946 ?',
    text: "Vous avez six essais. Après chaque mauvaise réponse, vous obtenez la distance et la direction jusqu'à la réponse, et une photo plus récente du même endroit.",
    start: 'Voir la photo du jour',
  },
  game: {
    attempt: 'Essai {current} sur {max}',
    won: "Trouvé à l'essai {tries} sur {max}. Choisissez les années pour voir comment le lieu a changé.",
    lostTitle: "C'était {place}",
    lost: 'Choisissez les années pour voir comment le lieu a changé. Un nouveau lieu demain.',
    copy: 'Copier le résultat',
    copied: 'Copié',
    nickname: 'Nom dans le classement',
    add: 'Ajouter',
  },
  errors: {
    nicknameTaken: 'Ce nom est déjà dans le classement du jour. Choisissez-en un autre.',
    notReady: "La photo du jour n'est pas encore prête. Réessayez plus tard.",
    generic: 'Une erreur est survenue. Rechargez la page pour continuer.',
  },
  photo: {
    alt: 'Photo aérienne, {year}',
    years: 'Année de la photo',
    hidden: 'Photo {position}, pas encore dévoilée',
  },
  place: {
    question: 'Quel est ce lieu ?',
    guess: 'Valider',
  },
  guesses: {
    label: 'Vos réponses',
    found: 'Trouvé',
  },
  directions: {
    NORTH: 'vers le nord',
    NORTH_EAST: 'vers le nord-est',
    EAST: "vers l'est",
    SOUTH_EAST: 'vers le sud-est',
    SOUTH: 'vers le sud',
    SOUTH_WEST: 'vers le sud-ouest',
    WEST: "vers l'ouest",
    NORTH_WEST: 'vers le nord-ouest',
  },
  leaderboard: {
    title: 'Classement du jour',
    empty: 'Aucun score pour le moment.',
    player: 'Joueur',
    result: 'Résultat',
    time: 'Temps',
    champion: 'Roi ou reine de la lutte suisse',
  },
};
