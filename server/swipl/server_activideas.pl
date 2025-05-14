% On charge les modules nécessaires
:- use_module(library(socket)). % Pour la gestion des sockets
:- use_module(library(thread)). % Pour la gestion des threads
:- use_module(library(readutil)). % Pour la lecture des entrées
:- use_module(library(filesex)). % Pour la gestion des fichiers
:- use_module(library(apply)). % Pour la gestion des prédicats
:- use_module(library(lists)). % Pour la gestion des listes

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
    init_session(Session), % On initialise une session (pour bien séparer chaque client et ne pas mélanger les variables entre les clients)
    format('Session ~w démarrée pour le client.~n', [Session]),
    write(Out, 'Bienvenue sur le serveur ActivIdeas.'), nl(Out),
    flush_output(Out), % On vide le buffer de sortie
    client_loop(Session, In, Out), % On lance la boucle de lecture
    close(In),
    close(Out),
    format('Session ~w terminée.~n', [Session]).

% Boucle de lecture des entrées du client
client_loop(Session, In, Out) :-
    read_line_to_codes(In, Codes),
    (Codes == end_of_file -> % Si on reçoit EOF, on termine la session
        write(Out, 'Connexion terminée.'), nl(Out),
        flush_output(Out);
      atom_codes(Line, Codes),
      format('Reçu dans session ~w: ~w~n', [Session, Line]),
      catch(term_to_atom(Term, Line), E,
            (format(Out, 'Erreur de parsing dans session ~w: ~w~n', [Session, E]), fail)),
      dispatch(Term, Session, In, Out)
    ).

% Gestion des commandes
dispatch(quit, _, _, Out) :- % Si on reçoit la commande quit, on termine la session
    write(Out,'Au revoir.'), nl(Out), flush_output(Out).

dispatch(reset, OldSession, In, Out) :- % Si on reçoit la commande reset, on réinitialise la session
    abolish_session(OldSession),
    init_session(NewSession),
    write(Out,'Session réinitialisée.'), nl(Out), flush_output(Out),
    client_loop(NewSession, In, Out).

% ajoute une liste de participants dans la session
dispatch(add_participants(List), Session, In, Out) :-
    Session:forall(
      member(participant(N,B,D,I,P,Dist,TL,R,A,E,MT,L,Ages,AP,PM), List),
      Session:assertz(participant(N,B,D,I,P,Dist,TL,R,A,E,MT,L,Ages,AP,PM))
    ),
    write(Out,'Participants ajoutés.'), nl(Out), flush_output(Out),
    client_loop(Session, In, Out).

% ajoute une liste d’activités
dispatch(add_activities(List), Session, In, Out) :-
    Session:forall(
      member(activite(Nom,Cout,Cre,Prio,Dur,Int,Lieu,AllP,EM,Reg,MT,DistM,MaxP,LangReq,AgeMin), List),
      Session:assertz(activite(Nom,Cout,Cre,Prio,Dur,Int,Lieu,AllP,EM,Reg,MT,DistM,MaxP,LangReq,AgeMin))
    ),
    write(Out,'Activités ajoutées.'), nl(Out), flush_output(Out),
    client_loop(Session, In, Out).

% demande la meilleure activité pour une personne
dispatch(best_person(Perso,Act,Score), Session, In, Out) :-
    format(user_error, "  → meilleure_activite_personne(~w) → ", [Perso]),
    ( Session:meilleure_activite_personne(Perso,Act,Score) ->
        format(user_error, "OK: ~w (score=~w)~n", [Act,Score]),
        format(Out,'~w (score=~w)~n',[Act,Score])
    ; format(user_error,"FAILED~n",[]),
    write(Out,'aucune'), nl(Out)
    ), flush_output(Out),
    client_loop(Session, In, Out).

% demande la meilleure activité pour un groupe
dispatch(best_group(G,Act,Score), Session, In, Out) :-
    ( Session:meilleure_activite_groupe(G,Act,Score) ->
        format(Out,'~w (score=~w)~n',[Act,Score])
    ; write(Out,'aucune'), nl(Out)
    ), flush_output(Out),
    client_loop(Session, In, Out).

% commande non reconnue
dispatch(Other, _, _, Out) :-
  format(Out, 'Erreur : commande inconnue : ~w~n', [Other]),
  flush_output(Out).

% Initialisation de la session
% On crée un module pour chaque session afin de ne pas mélanger les variables & fichiers entre les clients
init_session(Session) :-
    get_time(T), % On crée le token basé sur l'heure  
    atom_concat(session_, T, Session), % On crée le nom du module
    (current_module(Session) -> true; create_module(Session)).

% Suppression de la session
abolish_session(Session) :-
    current_module(Session),
    forall(current_predicate(Session:Name/Arity), abolish(Session:Name, Arity)),
    format('Module ~w supprimé.~n', [Session]).

% Création du module
create_module(Session) :-
    % compile activideas.pl DANS le module Session
    load_files('../../activideas.pl', [ module(Session)]),
    create_prolog_flag(Session:unknown, error, [type(atom)]),
    assertz((Session:dummy :- true)). 