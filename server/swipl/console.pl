% On charge les modules nécessaires
:- use_module(library(socket)). % Pour la gestion des sockets
:- use_module(library(thread)). % Pour la gestion des threads
:- use_module(library(readutil)). % Pour la lecture des entrées
:- use_module(library(filesex)). % Pour la gestion des fichiers
:- use_module(library(apply)). % Pour la gestion des prédicats
:- use_module(library(lists)). % Pour la gestion des listes

% On définit le prédicat pour afficher les messages d'erreur (on les convertit en string)
:- if(\+ current_predicate(exception_message_string/2)).
exception_message_string(Error, Msg) :- term_string(Error, Msg).
:- endif.

% On définit le port d'écoute du serveur
port(60000).

% A l'initialisation du programme on lance le serveur
:- initialization(start_server).

% On crée le serveur
start_server :-
    port(Port), % On récupère le port
    tcp_socket(Socket), % On crée le socket
    tcp_bind(Socket, Port), % On le lie au port
    tcp_listen(Socket, 5), % On écoute les connexions
    format('Serveur ActivIdeas - Console lancé sur le port ~w~n', [Port]),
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
    write(Out, 'Bienvenue sur le serveur ActivIdeas - Console.'), nl(Out),
    prompt(Out), % On affiche le prompt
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
      catch(term_to_atom(Term, Line), E, % On essaie de parser la ligne
            (exception_message_string(E, Msg),
              format('Erreur de parsing dans session ~w: ~w~n', [Session, Msg]),
              Term = error)),
      handle_term(Term, Session, In, Out)). % On gère la ligne reçue si pas d'erreur
    
% Gestion des commandes
handle_term(quit, _, _, Out) :- % Si on reçoit la commande quit, on termine la session
    write(Out, 'Au revoir.'), nl(Out),
    flush_output(Out).

handle_term(reset, OldSession, In, Out) :- % Si on reçoit la commande reset, on réinitialise la session (i.e. on crée un nouveau module pour effacer les variables et fichiers)
    abolish_session(OldSession),
    init_session(NewSession),
    write(Out, 'Session réinitialisée.'), nl(Out),
    prompt(Out),
    flush_output(Out),
    client_loop(NewSession, In, Out).

% Si on reçoit la commande load_file, on charge le fichier
handle_term(load_file(String), Session, In, Out) :-
    catch((load_theory_from_string(Session, String) -> write(Out, 'Fichier chargé avec succès.'), nl(Out);
          write(Out, 'Erreur lors du chargement du fichier.'), nl(Out)),
        Error,
        (write(Out, 'Erreur: '),
          write_term(Out, Error, [quoted(true)]), nl(Out))),
    safe_log('Fichier chargé ou erreur'),
    prompt(Out),
    flush_output(Out),
    client_loop(Session, In, Out).

% Si on reçoit une requête, on l'exécute
handle_term(Query, Session, In, Out) :-
    catch((term_variables(Query, Vars), % On récupère les variables de la requête
          (Vars \= [] -> % Cas 1 : si la requête contient des variables
              findall(Query, Session:Query, Results),
              (Results == [] -> write(Out, 'false.'), nl(Out), safe_log(false);
                maplist(write_term_safe(Out), Results),
                safe_log(Results));
              catch((Session:Query -> % Cas 2 : si c'est une requête booléenne
                      write(Out, 'true.'), nl(Out), safe_log(true);
                      write(Out, 'false.'), nl(Out), safe_log(false)),
                ErrorBool,
                (write(Out, 'Erreur: '),
                  write_term(Out, ErrorBool, [quoted(true)]), nl(Out),
                  safe_log(error(ErrorBool))
                )))),
        Error, % On gère les erreurs
        (catch((write(Out, 'Erreur: '),
                  write_term(Out, Error, [quoted(true)]), nl(Out)),
                E2,
                (write(Out, 'Erreur inconnue: '),
                  write_term(Out, E2, [quoted(true)]), nl(Out)
                )),
            catch(safe_log(error(Error)), _, true))),
    prompt(Out), flush_output(Out),
    client_loop(Session, In, Out).

% Affichage du prompt
prompt(Out) :- write(Out, '?- '), nl(Out), flush_output(Out).

% Affichage de la réponse
write_term_safe(Out, Term) :-
    catch((write_term(Out, Term, [quoted(true)]), write(Out, '.'), nl(Out)),
        E, (write(Out, 'Erreur affichage : '), write_term(Out, E, [quoted(true)]), nl(Out))).

% Log de la réponse
safe_log(Resp) :-
    catch((write('Réponse envoyée : '), write_term(Resp, [quoted(true)]), nl),
        E, (write('Erreur lors du log : '), write_term(E, [quoted(true)]), nl)).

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
    create_prolog_flag(Session:unknown, error, [type(atom)]),
    assertz((Session:dummy :- true)).    

% Chargement d'un fichier dans le module
load_theory_from_string(Module, String) :-
    generate_tmp_file('.pl', TempFile),
    setup_call_cleanup( % On crée un fichier temporaire
        open(TempFile, write, Stream, [encoding(utf8)]),
        write(Stream, String),
        close(Stream)
    ),
    catch(Module:consult(TempFile), Error,
          (delete_file(TempFile), throw(Error))),
    delete_file(TempFile).

% Génération d'un fichier temporaire
generate_tmp_file(Ext, TempFile) :-
    get_time(Time),
    number_chars(Time, Chars),
    atom_chars(TimeAtom, Chars),
    format(atom(TempFile), '/tmp/temp_~w~w', [TimeAtom, Ext]).
