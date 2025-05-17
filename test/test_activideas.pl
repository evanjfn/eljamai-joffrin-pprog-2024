:- begin_tests(activideas).
:- ensure_loaded('../activideas').
:- ensure_loaded('fixtures').

% --- CONTRAINTES DE BASE ---

% Vérifie si p1 a assez de budget pour participer à l'activité 'cinema'.
test(budget_suffisant_true) :-
    budget_suffisant(p1, cinema), !.

% Vérifie si p3 a assez de budget pour l'activité 'gastronomique'.
test(budget_suffisant_false, [fail]) :-
    budget_suffisant(p3, gastronomique).

% Vérifie que p1 a des disponibilités compatibles avec 'cinema'.
test(disponibilites_compatibles_true) :-
    disponibilites_compatibles(p1, cinema), !.

% Vérifie que p18 n'a aucun créneau commun avec 'bowling'.
test(disponibilites_compatibles_false, [fail]) :-
    disponibilites_compatibles(p18, bowling).

% Vérifie si la distance entre p3 et 'musee' est acceptable.
test(distance_acceptable_true) :-
    distance_acceptable(p3, musee), !.

% Vérifie si p3 peut participer à 'aventure' malgré la distance.
test(distance_acceptable_false, [fail]) :-
    distance_acceptable(p3, aventure).

% Vérifie que p1 a suffisamment de temps libre pour 'cinema'.
test(temps_libre_suffisant_true) :-
    temps_libre_suffisant(p1, cinema), !.

% Vérifie que p2 n'a pas assez de temps libre pour 'concert'.
test(temps_libre_suffisant_false, [fail]) :-
    temps_libre_suffisant(p2, concert).

% Vérifie la compatibilité entre p1 et p4.
test(compatibles_true) :-
    compatibles(p1, p4), !.

% Vérifie que p2 et p3 sont incompatibles.
test(compatibles_false, [fail]) :-
    compatibles(p2, p3).

% --- CONTRAINTES CARACTÉRISTIQUES ---

% Vérifie que p1 n’a pas d’allergie incompatible avec 'cinema'.
test(allergies_compatibles_true) :-
    allergies_compatibles(p1, cinema), !.

% Vérifie que p11 a une allergie incompatible avec 'gastronomique'.
test(allergies_compatibles_false, [fail]) :-
    allergies_compatibles(p11, gastronomique).

% Vérifie si le niveau d'énergie de p4 est suffisant pour 'aventure'.
test(energie_suffisante_true) :-
    energie_suffisante(p4, aventure), !.

% Vérifie si p2 a assez d'énergie pour 'concert'.
test(energie_suffisante_false, [fail]) :-
    energie_suffisante(p2, concert).

% Vérifie que le régime alimentaire de p4 est compatible avec 'gastronomique'.
test(regime_compatible_true) :-
    regime_compatible(p4, gastronomique), !.

% Vérifie que le régime alimentaire de p3 est incompatible avec 'gastronomique'.
test(regime_compatible_false, [fail]) :-
    regime_compatible(p3, gastronomique).

% Vérifie si p1 a un mode de transport compatible avec 'cinema'.
test(transport_compatible_true) :-
    transport_compatible(p1, cinema), !.

% Vérifie si p13 ne dispose d'aucun transport compatible avec 'velo'.
test(transport_compatible_false, [fail]) :-
    transport_compatible(p13, velo).

% Vérifie que p4 a l'âge suffisant pour 'concert'.
test(age_suffisant_true) :-
    age_suffisant(p4, concert), !.

% Vérifie que p19 n'a pas l'âge requis pour 'aventure'.
test(age_suffisant_false, [fail]) :-
    age_suffisant(p19, aventure).

% Vérifie que p1 parle une langue compatible avec 'cinema'.
test(langue_compatible_true) :-
    langue_compatible(p1, cinema), !.

% Vérifie que p16 ne parle aucune langue requise pour 'escapeGame'.
test(langue_compatible_false, [fail]) :-
    langue_compatible(p16, escapeGame).

% Vérifie que 'cinema' est bien une des préférences de p1.
test(preference_compatible_true) :-
    preference_compatible(p1, cinema), !.

% Vérifie que 'karaoke' n’est pas une préférence de p1.
test(preference_compatible_false, [fail]) :-
    preference_compatible(p1, karaoke).

% --- PARTICIPATIONS ---

% Vérifie que p4 n'a pas encore atteint son quota d'activités.
test(participation_autorisee_true) :-
    participation_autorisee(p4), !.

% Vérifie que p7 a déjà atteint son quota d'activités.
test(participation_autorisee_false, [fail]) :-
    participation_autorisee(p7).

% Vérifie que p1 n'a pas dépassé le nombre de participations à 'randonnee'.
test(participation_activite_autorisee_true) :-
    participation_activite_autorisee(p1, randonnee), !.

% Vérifie que p17 a déjà atteint le max de participations pour 'bowling'.
test(participation_activite_autorisee_false, [fail]) :-
    participation_activite_autorisee(p17, bowling).

% --- COMPATIBILITÉ GLOBALE ---

% Vérifie que p1 satisfait toutes les contraintes pour 'cinema'.
test(activite_strictement_compatible_true) :-
    activite_strictement_compatible(p1, cinema), !.

% Vérifie que p3 ne satisfait pas toutes les contraintes pour 'gastronomique'.
test(activite_strictement_compatible_false, [fail]) :-
    activite_strictement_compatible(p3, gastronomique).

% Vérifie que le groupe [p1, p4] satisfait toutes les contraintes pour 'cinema'.
test(activite_strictement_compatible_groupe_true) :-
    activite_strictement_compatible_groupe([p1, p4], cinema), !.

% Vérifie que le groupe [p2, p3] n'est pas compatible avec 'musee'.
test(activite_strictement_compatible_groupe_false, [fail]) :-
    activite_strictement_compatible_groupe([p2, p3], musee).

% --- SCORES ---

% Vérifie si le score d'activité pour p1 et 'cinema' est bien un nombre.
test(score_activite_ok) :-
    score_activite(p1, cinema, S),
    number(S), !.

% Vérifie si le score global pour le groupe [p1, p4] sur 'cinema' est un nombre.
test(score_activite_groupe_ok) :-
    score_activite_groupe([p1, p4], cinema, S),
    number(S), !.

% --- ACTIVITES OPTIMALES ---

% Vérifie que la meilleure activité pour p1 retourne bien une activité et un score.
test(meilleure_activite_personne_ok) :-
    meilleure_activite_personne(p1, A, S),
    atom(A), number(S), !.

% Vérifie que la meilleure activité pour le groupe [p1, p4] retourne bien une activité et un score.
test(meilleure_activite_groupe_ok) :-
    meilleure_activite_groupe([p1, p4], A, S),
    atom(A), number(S), !.

% Vérifie que l'activité optimale de p1 est bien parmi ses préférences.
test(activite_optimale_personne_pref) :-
    meilleure_activite_personne(p1, Act, _),
    member(Act, [cinema, randonnee]), !.

:- end_tests(activideas).