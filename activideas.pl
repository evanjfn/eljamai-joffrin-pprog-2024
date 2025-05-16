% Participants
% participant(Nom, Budget, Disponibilités, Incompatibilités, Préférences, Distance, TempsLibre, PréférencesAlimentaires, Allergies, NiveauÉnergie, ModesTransport, LanguesParlées, Âge, ActivitésPassées, ParticipationMaxSemaine).
% - Nom : nom du participant
% - Budget : montant maximal que le participant est prêt à dépenser pour une activité
% - Disponibilités : ensemble des jours de la semaine où le participant est libre (ex. [lundi, jeudi])
% - Incompatibilités : liste des participants avec qui ce participant refuse de faire des activités (ex. [p3, p7])
% - Préférences : liste des activités privilégiées par le participant (ex. [cinema, bowling])
% - Distance : distance maximale (en km) que le participant est disposé à parcourir pour faire une activité
% - TempsLibre : nombre d'heures libres par jour dont dispose le participant
% - PréférencesAlimentaires : liste des régimes alimentaires suivis (ex. [vegetarien, halal, sans_gluten])
% - Allergies : liste d'allergies à prendre en compte (ex. [arachides, lactose])
% - NiveauÉnergie : niveau d'énergie du participant (faible, moyen, élevé)
% - ModesTransport : liste des moyens de transport que le participant peut utiliser (ex. [voiture, bus, metro])
% - LanguesParlées : liste des langues que le participant maîtrise (ex. [francais, anglais])
% - Âge : âge du participant
% - ActivitésPassées : liste des activités déjà pratiquées dans la semaine
% - ParticipationMaxSemaine : nombre maximal d'activités auxquelles le participant peut participer au cours d'une même semaine

% participant(p1, 50, [lundi, mardi, jeudi], [], [cinema, randonnee], 10, 3, [vegetarien], [lactose], moyen, [voiture, metro], [francais, anglais], 25, [cinema, bowling], 3).
% participant(p2, 80, [mercredi, vendredi], [p3], [cuisine, concert], 5, 2, [], [], faible, [bus, metro], [francais], 30, [cuisine], 2).
% participant(p3, 30, [samedi, dimanche], [p2], [musee, yoga], 2, 4, [vegan], [arachides], faible, [velo, bus], [francais, anglais], 22, [musee], 2).
% participant(p4, 120, [lundi, mercredi, samedi], [], [concert, gastronomique], 15, 5, [kosher], [], eleve, [voiture], [francais, anglais], 40, [], 4).
% participant(p5, 60, [mardi, jeudi, vendredi], [], [theatre, randonnee], 3, 2, [], [gluten], moyen, [metro, bus], [francais], 28, [theatre], 2).
% participant(p6, 45, [lundi, mardi, vendredi], [], [cinema, gastronomie, yoga], 12, 4, [vegetarien, halal], [], moyen, [voiture, bus], [francais], 27, [yoga, randonnee], 3).
% participant(p7, 20, [samedi], [p9], [musee, cinema], 1, 3, [], [arachides, lactose], faible, [marche, bus], [francais], 21, [musee], 1).
% participant(p8, 100, [jeudi, vendredi, samedi], [], [concert, bowling], 20, 5, [halal], [], eleve, [voiture, bus, metro], [francais, anglais, espagnol], 35, [bowling, concert], 3).
% participant(p9, 70, [mercredi, samedi, dimanche], [p7], [cuisine, theatre], 2, 2, [vegan], [lactose], moyen, [velo, bus], [francais, anglais], 26, [cuisine, theatre], 2).
% participant(p10, 150, [lundi, mardi, mercredi, jeudi, vendredi, samedi], [], [aventure, concert, gastronomique], 50, 6, [halal, kosher], [], eleve, [voiture, bus, train], [francais, anglais], 50, [concert, gastronomique], 5).
% participant(p11, 35, [vendredi, dimanche], [], [bowling, karaoke], 4, 3, [], [arachides, gluten], moyen, [bus, metro], [francais], 29, [karaoke], 2).
% participant(p12, 90, [lundi, mardi, vendredi, dimanche], [], [cuisine, musee, yoga], 8, 4, [vegetarien], [], moyen, [voiture, metro], [francais, anglais], 32, [yoga], 3).
% participant(p13, 25, [samedi, dimanche], [], [theatre, cinema], 3, 2, [], [lactose], faible, [bus, marche], [francais], 19, [], 1).
% participant(p14, 110, [mercredi, jeudi, dimanche], [p10], [gastronomique, concert, musee], 30, 5, [kosher, vegetarien], [], eleve, [voiture, bus], [francais, anglais], 45, [musee, gastronomique], 3).
% participant(p15, 15, [lundi, mardi], [], [yoga, theatre, musee], 2, 2, [], [gluten, lactose], faible, [marche, bus], [francais], 18, [theatre], 1).

% Activités
% activite(Nom, Prix, Créneaux, Priorité, Durée, Intensité, Lieu, AllergiesPossibles, EnergieMinimale, RegimesAlimentairesProposes, ModesTransport, DistanceMoyenne, ParticipationMaxPers, LanguesRequises, AgeMin).
% - Nom : intitulé de l'activité
% - Prix : coût par participant pour cette activité
% - Créneaux : jours de la semaine où l'activité est accessible
% - Priorité : indice de priorité, plus il est élevé, plus l'activité est considérée comme intéressante
% - Durée : nombre d'heures nécessaires pour réaliser l'activité
% - Intensité : niveau d'intensité (calme, moyen, actif, dynamique)
% - Lieu : type d'environnement où se déroule l'activité (intérieur, extérieur)
% - AllergiesPossibles : liste d'allergènes potentiels, vide si aucune contrainte
% - EnergieMinimale : niveau d'énergie minimal requis (faible, moyen, élevé)
% - RegimesAlimentairesProposes : liste des régimes alimentaires compatibles proposés, vide si non applicable
% - ModesTransport : moyens de transport recommandés ou possibles pour s'y rendre
% - DistanceMoyenne : distance typique (en km) pour accéder à l'activité
% - ParticipationMaxPers : nombre maximum de fois où un même participant peut participer à cette activité au cours d'une même semaine
% - LanguesRequises : liste des langues nécessaires pour l'activité ou vide si non restreint
% - AgeMin : âge minimum requis pour participer à l'activité

% activite(cinema, 10, [lundi, mardi, mercredi, jeudi, vendredi, samedi, dimanche], 3, 2, calme, interieur, [], faible, [], [metro, bus, voiture], 10, 3, [francais], 5).
% activite(randonnee, 0, [samedi, dimanche], 4, 4, actif, exterieur, [], moyen, [], [voiture, bus], 20, 3, [], 16).
% activite(concert, 40, [vendredi, samedi], 5, 3, dynamique, interieur, [], moyen, [], [voiture, metro, bus], 15, 2, [francais, anglais], 15).
% activite(gastronomique, 60, [mercredi, jeudi, vendredi, samedi], 5, 2, calme, interieur, [gluten, lactose, arachides], faible, [vegetarien, halal, kosher], [voiture, bus], 10, 2, [francais], 0).
% activite(bowling, 15, [mardi, mercredi, jeudi, vendredi, samedi, dimanche], 2, 2, moyen, interieur, [], moyen, [], [voiture, bus, metro], 5, 3, [], 10).
% activite(musee, 8, [lundi, mercredi, samedi, dimanche], 3, 2, calme, interieur, [], faible, [], [bus, metro, marche], 2, 2, [francais], 5).
% activite(theatre, 25, [jeudi, vendredi, samedi], 4, 3, calme, interieur, [], faible, [], [bus, metro], 3, 3, [francais], 5).
% activite(cuisine, 20, [mardi, jeudi, vendredi], 4, 2, moyen, interieur, [gluten, lactose, arachides], faible, [vegetarien, vegan, halal, kosher], [bus, metro, voiture], 5, 2, [francais], 12).
% activite(yoga, 10, [lundi, mardi, jeudi], 3, 1, calme, interieur, [], faible, [], [bus, marche, metro], 2, 4, [francais, anglais], 12).
% activite(karaoke, 10, [samedi, dimanche], 2, 3, dynamique, interieur, [], moyen, [], [metro, bus], 3, 2, [francais], 13).
% activite(aventure, 80, [samedi, dimanche], 5, 6, actif, exterieur, [], eleve, [], [voiture, bus, train], 50, 1, [francais, anglais], 18).
% activite(spa, 70, [lundi, mardi, mercredi], 3, 2, calme, interieur, [], faible, [], [voiture, bus], 15, 2, [], 18).
% activite(velo, 5, [samedi, dimanche], 3, 2, actif, exterieur, [], moyen, [], [velo], 5, 3, [], 12).
% activite(atelierPeinture, 15, [mardi, mercredi], 2, 3, calme, interieur, [], faible, [], [bus, metro], 2, 2, [francais], 5).
% activite(escapeGame, 30, [lundi, mardi, mercredi, jeudi, vendredi], 4, 2, dynamique, interieur, [], moyen, [], [bus, metro, voiture], 4, 2, [francais, anglais], 18).

% Activités et participants
:- dynamic participant/15, activite/15.
:- thread_local participant/15, activite/15.
:- use_module(library(lists)).
:- use_module(library(apply)).

% Contraintes de base

% budget_suffisant(Personne, Activite)
% Vrai si la personne possède un budget >= au coût de l'activité
budget_suffisant(Personne, Activite) :-
    participant(Personne, Budget, _, _, _, _, _, _, _, _, _, _, _, _, _),
    activite(Activite, Cout, _, _, _, _, _, _, _, _, _, _, _, _, _),
    Budget >= Cout.

% disponibilites_compatibles(Personne, Activite)
% Vrai si la personne et l'activité partagent au moins un créneau commun
disponibilites_compatibles(Personne, Activite) :-
    participant(Personne, _, Disponibilites, _, _, _, _, _, _, _, _, _, _, _, _),
    activite(Activite, _, Creneaux, _, _, _, _, _, _, _, _, _, _, _, _),
    intersection(Disponibilites, Creneaux, Intersection),
    Intersection \= [].

% distance_acceptable(Personne, Activite)
% Vrai si la distance moyenne de l'activité est inférieure ou égale à la distance maximale que la personne est disposée à parcourir
distance_acceptable(Personne, Activite) :-
    participant(Personne, _, _, _, _, Distance, _, _, _, _, _, _, _, _, _),
    activite(Activite, _, _, _, _, _, _, _, _, _, _, DistanceMoyenne, _, _, _),
    DistanceMoyenne =< Distance.

% temps_libre_suffisant(Personne, Activite)
% Vrai si la durée de l'activité est <= au temps libre quotidien du participant
temps_libre_suffisant(Personne, Activite) :-
    participant(Personne, _, _, _, _, _, TempsLibre, _, _, _, _, _, _, _, _),
    activite(Activite, _, _, _, Duree, _, _, _, _, _, _, _, _, _, _),
    TempsLibre >= Duree.

% compatibles(P1, P2)
% Vrai si P1 et P2 ne figurent pas dans la liste d'incompatibilités l'un de l'autre
compatibles(P1, P2) :-
    participant(P1, _, _, Incompatibles1, _, _, _, _, _, _, _, _, _, _, _),
    participant(P2, _, _, Incompatibles2, _, _, _, _, _, _, _, _, _, _, _),
    \+ member(P2, Incompatibles1),
    \+ member(P1, Incompatibles2).

% Contraintes de caractéristiques du participant

% allergies_compatibles(Personne, Activite)
% Vrai si le participant n'a pas d'allergènes présents dans l'activité
allergies_compatibles(Personne, Activite) :-
    participant(Personne, _, _, _, _, _, _, _, Allergies, _, _, _, _, _, _),
    activite(Activite, _, _, _, _, _, _, AllergiesPossibles, _, _, _, _, _, _, _),
    intersection(Allergies, AllergiesPossibles, Intersection),
    Intersection == [].

% energie_suffisante(Personne, Activite)
% Vrai si le niveau d'énergie du participant est suffisant pour l'activité
energie_suffisante(Personne, Activite) :-
    participant(Personne, _, _, _, _, _, _, _, _, NiveauEnergie, _, _, _, _, _),
    activite(Activite, _, _, _, _, _, _, _, EnergieMinimale, _, _, _, _, _, _),
    niveau_energie_superieur(NiveauEnergie, EnergieMinimale).

% Définition des niveaux d'énergie (faible < moyen < élevé)
niveau_energie_superieur(eleve, _). % élevé peut accéder à tout
niveau_energie_superieur(moyen, moyen). % moyen peut accéder à moyen...
niveau_energie_superieur(moyen, faible). % ...et à faible
niveau_energie_superieur(faible, faible). % faible ne peut accéder qu'à faible

% regime_compatible(Personne, Activite)
% Vrai si le régime alimentaire du participant est compatible avec celui exigé par l'activité (ou si l'activité n'a pas de régime imposé).
regime_compatible(Personne, Activite) :-
    participant(Personne, _, _, _, _, _, _, RegimesPerso, _, _, _, _, _, _, _),
    activite(Activite, _, _, _, _, _, _, _, _, RegimesActivite, _, _, _, _, _),
    ( RegimesActivite == []
    ; member(omnivore, RegimesPerso)
    ; (intersection(RegimesPerso, RegimesActivite, Intersection),
       Intersection \= [])
    ).

% transport_compatible(Personne, Activite)
% Vrai si le participant dispose au moins d'un mode de transport requis pour accéder à l'activité
transport_compatible(Personne, Activite) :-
    participant(Personne, _, _, _, _, _, _, _, _, _, ModesTransportPerso, _, _, _, _),
    activite(Activite, _, _, _, _, _, _, _, _, _, ModesTransportActivite, _, _, _, _),
    ( ModesTransportActivite == []
    ; intersection(ModesTransportPerso, ModesTransportActivite, Intersection),
    Intersection \= []
    ).

% age_suffisant(Personne, Activite)
% Vrai si l'âge du participant est supérieur ou égal à l'âge minimum requis pour l'activité
age_suffisant(Personne, Activite) :-
    participant(Personne, _, _, _, _, _, _, _, _, _, _, _, Age, _, _),
    activite(Activite, _, _, _, _, _, _, _, _, _, _, _, _, _, AgeMin),
    Age >= AgeMin.

% langue_compatible(Personne, Activite)
% Vrai si l'activité n'exige pas de langue particulière ou si le participant parle au moins une langue requise
langue_compatible(Personne, Activite) :-
    participant(Personne, _, _, _, _, _, _, _, _, _, _, LanguesParlees, _, _, _),
    activite(Activite, _, _, _, _, _, _, _, _, _, _, _, _, LanguesRequises, _),
    ( LanguesRequises == []
    ; intersection(LanguesParlees, LanguesRequises, Intersection),
      Intersection \= []
    ).

% preference_compatible(Personne, Activite)
% Vrai si l'activité figure parmi les préférences du participant
preference_compatible(Personne, Activite) :-
    participant(Personne, _, _, _, Preferences, _, _, _, _, _, _, _, _, _, _),
    member(Activite, Preferences).

% participation_autorisee(Personne)
% Vrai si le participant n'a pas encore atteint son nombre maximal d'activités par semaine (ParticipationMaxSemaine)
participation_autorisee(Personne) :-
    participant(Personne, _, _, _, _, _, _, _, _, _, _, _, _, _, MaxParticipation),
    findall(A, participation_en_cours(Personne, A), ListeActivites),
    length(ListeActivites, NombreActuel),
    NombreActuel < MaxParticipation.

% participation_activite_autorisee(Personne, Activite)
% Vrai si le participant n'a pas déjà fait cette activité plus de fois que la limite fixée dans l'activité (ParticipationMaxPers)
participation_activite_autorisee(Personne, Activite) :-
    participant(Personne, _, _, _, _, _, _, _, _, _, _, _, _, ActivitesPassees, _),
    activite(Activite, _, _, _, _, _, _, _, _, _, _, _, ParticipationMaxPers, _, _),
    count_occurrences(Activite, ActivitesPassees, NbOccurrences),
    NbOccurrences < ParticipationMaxPers.

% participation_en_cours(Personne, Activite)
% Suppose que la liste ActivitesPassees dans participant(...) contient les activités faites cette semaine
% Vrai si Activite appartient à la liste des activités déjà pratiquées par le participant.
participation_en_cours(Personne, Activite) :-
    participant(Personne, _, _, _, _, _, _, _, _, _, _, _, _, ActivitesPassees, _),
    member(Activite, ActivitesPassees).

% Compatibilités entre activités et participants

% activite_strictement_compatible(+Personne, +Activite)
% Vrai si TOUTES les contraintes "bloquantes" sont satisfaites.
% (i.e. si l'activité est strictement compatible avec le participant donc true ou false)
activite_strictement_compatible(Personne, Activite) :-
    budget_suffisant(Personne, Activite),
    disponibilites_compatibles(Personne, Activite),
    distance_acceptable(Personne, Activite),
    temps_libre_suffisant(Personne, Activite),
    allergies_compatibles(Personne, Activite),
    energie_suffisante(Personne, Activite),
    regime_compatible(Personne, Activite),
    transport_compatible(Personne, Activite),
    age_suffisant(Personne, Activite),
    langue_compatible(Personne, Activite),
    participation_autorisee(Personne),
    participation_activite_autorisee(Personne, Activite).

% activite_strictement_compatible_groupe(+ListePersonnes, +Activite)
% Vrai si l'activité convient à TOUTES les personnes de la liste
% et qu'aucune incompatibilité n'existe au sein du groupe.
activite_strictement_compatible_groupe([], _).
activite_strictement_compatible_groupe([P|Autres], Activite) :-
    % P doit être strictement compatible avec Activite
    activite_strictement_compatible(P, Activite),
    % P doit être compatible avec chaque autre personne
    forall(member(Q, Autres), compatibles(P, Q)),
    % On continue pour le reste du groupe
    activite_strictement_compatible_groupe(Autres, Activite).

% Scores associés aux choix d'activités

% score_activite(+Personne, +Activite, -Score)
% Calcule un score pour une personne et une activité

score_activite(Personne, Activite, Score) :-
    score_budget(Personne, Activite, Sbud),
    score_distance(Personne, Activite, Sdist),
    score_temps(Personne, Activite, Stime),
    score_allergies(Personne, Activite, Sall),
    score_energie(Personne, Activite, Sener),
    score_preference(Personne, Activite, Spref),
    score_langue(Personne, Activite, Slang),
    % Somme des points
    Score is Sbud + Sdist + Stime + Sall + Sener + Spref + Slang.

% score_activite_groupe(+ListePersonnes, +Activite, -ScoreTotal)
% Calcule la somme des scores individuels de chaque personne pour l'activité donnée
score_activite_groupe([], _, 0).
score_activite_groupe([P|Reste], Activite, ScoreTotal) :-
    score_activite(P, Activite, S1),
    score_activite_groupe(Reste, Activite, S2),
    ScoreTotal is S1 + S2.

score_budget(Personne, Activite, 2) :-
    budget_suffisant(Personne, Activite), !.
score_budget(_, _, 0).

score_distance(Personne, Activite, 2) :-
    distance_acceptable(Personne, Activite), !.
score_distance(_, _, 0).

score_temps(Personne, Activite, 1) :-
    temps_libre_suffisant(Personne, Activite), !.
score_temps(_, _, 0).

score_allergies(Personne, Activite, 3) :-
    allergies_compatibles(Personne, Activite), !.
score_allergies(_, _, 0).

score_energie(Personne, Activite, 2) :-
    energie_suffisante(Personne, Activite), !.
score_energie(_, _, 0).

score_preference(Personne, Activite, 2) :-
    preference_compatible(Personne, Activite), !.
score_preference(_, _, 0).

score_langue(Personne, Activite, 1) :-
    langue_compatible(Personne, Activite), !.
score_langue(_, _, 0).

% Choix d'activités par recommandation

% meilleure_activite_personne(+Personne, -Activite, -ScoreMax)
% Renvoie une activité et son score, parmi celles qui ont le plus grand score
meilleure_activite_personne(Personne, Activite, ScoreMax) :-
    % On récupère toutes les activités possibles avec leurs scores
    findall(A-S, 
            ( activite(A, _, _, _, _, _, _, _, _, _, _, _, _, _, _),
              score_activite(Personne, A, S)
            ),
            Liste),
    % On trie la liste par score décroissant
    sort(2, @>=, Liste, ListeTriee),
    % On récupère la première activité de la liste triée
    ListeTriee = [Activite-ScoreMax|_].

% meilleure_activite_groupe(+ListePersonnes, -Activite, -ScoreMax)
% Renvoie l’activité et le score total maximum calculé pour ce groupe
meilleure_activite_groupe(ListePersonnes, Activite, ScoreMax) :-
    findall(A-S, 
            ( activite(A, _, _, _, _, _, _, _, _, _, _, _, _, _, _),
              score_activite_groupe(ListePersonnes, A, S)
            ),
            Liste),
    % On trie la liste par score décroissant
    sort(2, @>=, Liste, ListeTriee),
    % On récupère la première activité de la liste triée
    ListeTriee = [Activite-ScoreMax|_].

% Fonctions utilitaires

% count_occurrences(+Elem, +Liste, -Nb)
% Renvoie dans Nb le nombre d'occurrences de Elem dans Liste
count_occurrences(_, [], 0).
count_occurrences(X, [X|T], N) :-
    !,
    count_occurrences(X, T, N0),
    N is N0 + 1.
count_occurrences(X, [_|T], N) :-
    count_occurrences(X, T, N).
