% Participants
participant(alice, 50, [lundi, mardi, mercredi], [bob], [cinema, parc]).
participant(bob, 30, [mardi, jeudi], [alice], [cinema]).
participant(charlie, 40, [mardi, mercredi], [], [restaurant, parc]).
participant(diana, 60, [mercredi, jeudi], [bob, charlie], [escape_game, parc]).

% Activités
activite(cinema, 10, [mardi, jeudi], 3).
activite(restaurant, 20, [mercredi, jeudi], 2).
activite(parc, 5, [lundi, mardi, mercredi], 1).
activite(escape_game, 30, [jeudi], 4).

% Contraintes budget
budget_suffisant(Personne, Activite) :-
    participant(Personne, Budget, _, _, _),
    activite(Activite, Cout, _, _),
    Budget >= Cout.

% Contraintes disponibilités
disponibilites_compatibles(Personne, Activite) :-
    participant(Personne, _, Disponibilites, _, _),
    activite(Activite, _, Creneaux, _),
    intersection(Disponibilites, Creneaux, Intersection),
    Intersection \= [].

% Compatibilité entre les personnes
compatible(P1, P2) :-
    participant(P1, _, _, Incompatibles, _),
    \+ member(P2, Incompatibles).

% Préférences prises en compte
preference_compatible(Personne, Activite) :-
    participant(Personne, _, _, _, Preferences),
    member(Activite, Preferences).

% Peut participer
peut_participer(Personne, Activite) :-
    budget_suffisant(Personne, Activite),
    disponibilites_compatibles(Personne, Activite),
    preference_compatible(Personne, Activite).

% Activité possible pour un groupe
activite_possible_pour_groupe(Groupe, Activite) :-
    activite(Activite, _, _, _),
    forall(member(Personne, Groupe), peut_participer(Personne, Activite)),
    groupe_compatible(Groupe).

% Compatibilité dans un groupe
groupe_compatible([P1, P2 | Reste]) :-
    compatible(P1, P2),
    groupe_compatible([P2 | Reste]).
groupe_compatible([_]).

% Suggestions d activités pour un groupe
suggere_activites(Groupe, Suggestions) :-
    findall(Activite, activite_possible_pour_groupe(Groupe, Activite), Suggestions).