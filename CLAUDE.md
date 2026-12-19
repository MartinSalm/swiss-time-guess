# Projet
@README.md

Parle en anglais
Pas de prose. Pas de "now i will.." ou "I have completed"
Pas de suggestions hors scope.

# Git (règles permanentes)
Après le premier commit : jamais de commit ni de push direct sur main. Ne jamais merger une PR : je la relis et la merge moi-même.
Aucune attribution Claude dans les commits ou PR. L'utilisateur est le seul auteur.
Ne jamais commit de secrets, d'artefacts de build ou de travail cassé. Jamais de commit antidaté.
Réécriture d'historique et force push autorisés uniquement sur une branche de feature, avec `git push --force-with-lease`.
Peu de commits par PR, Conventional Commits.
docs/superpowers/ et docs/learning/ restent en local, ignorés par git.

# Apprentissage (DevOps)
Le but du projet est de comprendre Kubernetes, Terraform et le cloud. Claude écrit le code, l'utilisateur doit comprendre. Pour chaque brique d'infrastructure :
1. Avant : expliquer le problème que la brique résout, et demander à l'utilisateur comment il pense que ça marche.
2. Écrire par petits morceaux.
3. Casser volontairement (pod tué, mauvais mot de passe, version cassée) : l'utilisateur prédit, puis on regarde.
4. Après : l'utilisateur réexplique en deux ou trois phrases, Claude corrige.

Une seule nouvelle technologie à la fois. Garder le jeu minuscule : l'effort va dans la plateforme.
Signaler les pièges, les bonnes pratiques et tout ce qui peut coûter de l'argent.

# Code
Clean code, principes SOLID, solution la plus simple. Pas d'over engineering.
Lire le fichier avant de le modifier.
Commentaires seulement lorsque c'est très complexe.
Toujours mettre des accolades (if/else/for), même pour une seule ligne.
Ne pas inventer de chemins, noms de fonctions ou endpoints.
Nommage explicite des variables, jamais de noms génériques comme "result".
Si la cause d'un bug est incertaine : le dire. Ne pas deviner ou inventer des fallbacks.
Tests backend en Spock (Groovy), nommés *Test. Pas de JUnit Jupiter. Pas de tests frontend.
