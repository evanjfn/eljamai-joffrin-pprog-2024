# 15/10/2024 Aubian

[ ] Trouver une modélisation intéressante du problème de gestion de contraintes 
	(par exemple, telle personne a une certaine somme, telle personne est disponible 
		à tel ou tel endroit, incompatibilités entre participants)
[ ] Poser très clairement la/les modélisation(s)
[ ] Expliciter les outils que vous utiliserez

# 29/11/2024 Bernardi

NOT DONE

[X] Trouver une modélisation intéressante du problème de gestion de contraintes 
	(par exemple, telle personne a une certaine somme, telle personne est disponible 
		à tel ou tel endroit, incompatibilités entre participants)

[X] Poser très clairement la/les modélisation(s)

TODO
[X] Implementer un MWE (https://en.wikipedia.org/wiki/Minimal_reproducible_example)
	de 
		.un programme en Prolog, 
		.un ensemble de contraintes en Prolog.

# 13/12/2024 Aubian

Revenir la prochaine fois pour avoir l'avis d'un collègue (je n'arrive pas à évaluer la complexité du projet. J'ai l'impression que c'est un peu simple, peut-être que Giovanni et ou Aldric auront de meilleurs idées que moi sur quoi rajouter ?).

[ ] Rajouter des idées de contraintes en plus. Idées en vrac :
  - une contrainte du type 'je ne veux faire une activité que si et seulement si je suis avec ces personnes-là'
  - une contrainte du type 'je veux faire telle activité que si on est entre m et n à la faire'
  - une contrainte + originale

[ ] Faire un MWE dans le langage mobile de votre choix (Kotlin ?)

[ ] Implémentation rapide de comment stocker les contraintes de chaque utilisateur (quelle BDD ? -> en réalité, tous les choix vont être sensiblement équivalents)

# 29/01/2025

Fait :

[x] Rajouter des idées de contraintes en plus. Idées en vrac :
	- langues parlées
	- allergies
	- moyens de transports utilisables
	- ...
	
[x] Faire un MWE dans le langage mobile de votre choix (Kotlin ?)
(c'était déjà là)

[X] Implémentation rapide de comment stocker les contraintes de chaque utilisateur (quelle BDD ? -> en réalité, tous les choix vont être sensiblement équivalents)
-> script SQL

Discussions

- CI sur gitlab

À faire :

[~] écrire script CI
[~] faire tourner un exemple de Prolog sur Android (à vous de choisir le moyen technique)
[  ] configurer une instance de PostgreSQL
[ ] interrogation d'une BD Postgre depuis Android
([ ] mock/UI android) -> moins prioritaire

# 19/02/2025 Aubian

2 problèmes : la CI marche pas (je ne sais pas vous aider), appeller Prolog depuis Android est complexe. Compiler en local ne semble pas réaliste.
Il existe tuprolog, mais pas facile à utiliser. Au pire, ils peuvent faire des requêtes sur un serveur (plein de défauts)

[ ] essayer de faire marcher la CI sur un autre gitlab, si ça marche alors que ça ne marche pas avec Moule, contacter Laurent Pietroni
[ ] essayer de faire marcher tuprolog (au pire faire des requêtes serveur)
[ ] configurer et interroger un BDD postgreSQL

# 12/02/2025 Degorre

Fait

[ ] la CI fonctionne (build et test)
[ ] prise en main de tuprolog (appli android avec console prolog)
[ ] début backend avec API (REST JSON) d'interrogation de BDD postgre

À faire

[ ] "finir" API (mais co-développement avec le client)
[ ] amélioration de la console (notamment intégration de fichiers)
[ ] IG

Objectif : revenir la prochaine fois avec le MWE

# 02/04/2025 Aubian

Il y a un gros bug qui bloque tout (tuprolog qui reconnait pas un pattern matching simple).

[ ] Dans le README, rendre l'exécution du programme très claire
[ ] Essayer de résoudre le bug (?)
[ ] Trouver une autre solution (faire des appels sur un serveur qui fait tourner SWI-prolog)

# 09/04/2025 Aubian

DONE:

[X] Dans le README, rendre l'exécution du programme très claire
[X] Essayer de résoudre le bug (?)
[X] Trouver une autre solution (faire des appels sur un serveur qui fait tourner SWI-prolog)

Problème résolu en faisant des appels au serveur

TODO:

[ ] Connecter l'interface au client
[ ] Rajouter des tests
[ ] Notifications ? (je soupçonne que ce sera soit très dur, soit très facile)
