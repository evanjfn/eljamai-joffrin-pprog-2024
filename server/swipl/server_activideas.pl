% On charge les modules nécessaires
:- use_module(library(socket)). % Pour la gestion des sockets
:- use_module(library(thread)). % Pour la gestion des threads
:- use_module(library(readutil)). % Pour la lecture des entrées
:- use_module(library(filesex)). % Pour la gestion des fichiers

% Chargement du code activideas.pl
:- ensure_loaded('../../activideas.pl').

% On définit le port d'écoute du serveur
port(60001).

% A l'initialisation du programme on lance le serveur
:- initialization(start_server).

% On crée le serveur
start_server :-
    port(Port), % On récupère le port
    tcp_socket(Socket), % On crée le socket
    tcp_setopt(Socket, reuseaddr), % On le configure pour réutiliser l'adresse
    tcp_bind(Socket, Port), % On le lie au port
    tcp_listen(Socket, 5), % On écoute les connexions
    format('Serveur ActivIdeas démarré sur port ~w~n', [Port]),
    server_loop(Socket), % On lance la boucle d'écoute
    tcp_close_socket(Socket). % On boucle sur les connexions

% Boucle d'écoute des connexions
server_loop(Socket) :-
    tcp_accept(Socket, Client, Peer), % On accepte une connexion
    format('Nouvelle connexion : ~w~n', [Peer]), % On affiche l'adresse du client
    thread_create(handle_client(Client), _, [detached(true)]), % On crée un thread pour gérer le client
    server_loop(Socket). % On continue à écouter les connexions

% Gestion du client
handle_client(Client) :-
    tcp_open_socket(Client, In, Out), % On ouvre le socket
    set_stream(In, encoding(utf8)), % On définit l'encodage
    set_stream(Out, encoding(utf8)),
    write(Out, 'Bienvenue sur le serveur ActivIdeas.'), nl(Out),
    flush_output(Out), % On vide le buffer de sortie
    client_loop(In, Out), % On lance la boucle de lecture
    close(In),
    close(Out),
    format('Connexion client terminée.~n').

% Boucle de lecture des entrées du client
client_loop(In, Out) :-
    read_line_to_codes(In, Codes),
    (Codes == end_of_file -> % Si on reçoit EOF, on termine la connexion
        write(Out, 'Connexion terminée.'), nl(Out),
        flush_output(Out);
      atom_codes(Line, Codes),
      ( catch(term_to_atom(Term, Line), E,
            ( format(Out, 'Erreur de parsing : ~w~n', [E]), nl(Out), flush_output(Out), fail ))
        -> dispatch(Term, In, Out)
      ; client_loop(In, Out)
      )
    ).

% Gestion des commandes
dispatch(quit, _, Out) :- !, % Si on reçoit la commande quit, on termine la connexion
    write(Out,'Au revoir.'), nl(Out), flush_output(Out).

dispatch(reset, In, Out) :- !, % Si on reçoit la commande reset, on réinitialise la session
    retractall(participant(_,_,_,_,_,_,_,_,_,_,_,_,_,_,_)),
    retractall(activite(_,_,_,_,_,_,_,_,_,_,_,_,_,_,_)),
    write(Out,'Session réinitialisée.'), nl(Out), flush_output(Out),
    client_loop(In, Out).

% ajoute une liste de participants
dispatch(add_participants(List), In, Out) :- !,
    forall(
      member(P, List), assertz(P)
    ),
    write(Out,'Participants ajoutés.'), nl(Out), flush_output(Out),
    client_loop(In, Out).

% ajoute une liste d’activités
dispatch(add_activities(List), In, Out) :- !,
    forall(
      member(A, List), assertz(A)
    ),
    write(Out,'Activités ajoutées.'), nl(Out), flush_output(Out),
    client_loop(In, Out).

% demande la meilleure activité pour une personne
dispatch(best_person(Perso,Act,Score), In, Out) :-
    ( meilleure_activite_personne(Perso,Act,Score) ->
        format(Out,'~w (score=~w)~n',[Act,Score])
    ; write(Out,'aucune'), nl(Out)
    ), flush_output(Out),
    client_loop(In, Out).

% demande la meilleure activité pour un groupe
dispatch(best_group(G,Act,Score), In, Out) :-
    ( meilleure_activite_groupe(G,Act,Score) ->
        format(Out,'~w (score=~w)~n',[Act,Score])
    ; write(Out,'aucune'), nl(Out)
    ), flush_output(Out),
    client_loop(In, Out).

% commande non reconnue
dispatch(Other, In, Out) :-
  format(Out, 'Erreur : commande inconnue : ~w~n', [Other]),
  flush_output(Out),
  client_loop(In, Out).