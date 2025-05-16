# 📅 Projet long 2024-2025 - M1 Informatique
## ActivIdeas : Une application de gestion de contraintes d'activités de groupe

### Lancement et exécution du projet

- Disposer d'une connexion internet
- Dans Android Studio, importer le fichier ```build.gradle.kts``` situé le dossier ```kotlin```.
- Lancer l'émulateur.

Note : pour charger des fichiers dans la console, effectuer un glisser-déposer d'un fichier Prolog de son choix (comme *activideas.pl* à la racine de notre projet), dans l'émulateur, et cliquer sur "Importer un fichier".
Ensuite, il est possible d'effectuer des requêtes dans la console.

### 🔍 Problématique

Il nous est tous déjà arrivés de sortir à plusieurs, et de ne pas savoir où manger le soir... de longs débats à n'en plus finir, chacun mettant en valeur son point de vue (goûts, budget, distance...).

Nous avons tous déjà été confrontés à l'organisation d'un voyage entre amis et à mettre du temps à se décider sur la date, la destination, le programme de nos journées...

Comment concilier les contraintes de chacun tout en prenant des décisions optimales pour l'ensemble du groupe ? **ActivIdeas**, l'application mobile **Android** que nous créerions, se propose d'être la solution à ce problème.

Son principe ? Chaque participant exprime ses préférences et ses contraintes (disponibilités en termes de dates / heures, budget, compatibilités...) et l'application sélectionne une ou plusieurs suggestions d'activités (parmi celles proposées par les utilisateurs), optimisées pour maximiser la satisfaction du groupe, en mettant l'accent sur la collaboration.

Comment ? En **Kotlin** pour programmer l'application et son interface, avec **Prolog** pour modéliser les contraintes afin de trouver la ou les meilleurs activités pour le groupe selon des critères personnalisables.

### 🎯 Objectifs

**L'objectif principal du projet** est avant tout d'offrir une application innovante et intuitive qui modélise les contraintes d'un groupe et qui utilise des outils logiques (**Prolog**) pour résoudre les conflits de contraintes et priorise des critères selon les besoins des utilisateurs, tout en proposant des activités optimales.

**Les objectifs intermédiaires :**
- 📱 Création d'une interface intuitive pour saisir les contraintes et afficher les résultats.
- 🧮 Intégrer un moteur de contraintes basé sur **Prolog** pour modéliser et résoudre des contraintes complexes (qu'il s'agisse de disponiblités, de budgets, ou de compatibilités entre les participants).
- ⚙️ Développer un algorithme permettant de prioriser certains critères (par exemple maximiser le nombre de participants disponibles ou minimiser le coût total).
- 💻 Créer une base de données distante pour stocker les contraintes, les résultats, et les historiques d’activités.

**Les objectifs supplémentaires :**
- 🔔 Des notifications en temps réel pour alerter les participants des activités proposées ou des modifications de contraintes.

### 🧪 Testabilité

- ✅ Tests unitaires pour vérifier la saisie des contraintes, leur cohérence, la génération de résultats optimaux et la prise en compte des caractères de priorisation.
- 🧩 Tests fonctionnels pour s'assurer que les interactions entre participants fonctionnent, et pour valider l'intégrité des contraintes et la cohérence des suggestions d'activités renvoyées.
- 🔄 Tests d'intégration continue via les CI/CD de GitLab afin de valider chaque push.

### 🌟 Originalité du projet

Notre application **ActivIdeas** se distingue par :
- Son approche collaborative basée sur des outils logiques connus (**Prolog**) pour résoudre des contraintes complexes en fonction des préférences de chacun.
- La possibilité de prioriser différents critères pour s'adapter à chaque groupe.
- L'autonomie et l'indépendance des fonctionnalités et de l'application, conçues pour ne dépendre d'aucune API si ce n'est les API d'Android pour la partie graphique et l'interface de l'application, et les nôtres pour les appels réseau.

### ❓ Pourquoi ce n'est pas qu'un collage d'API ?

L'application est conçue pour fonctionner en grande partie sans dépendance à des API externes (hormis API Android, graphiques & développées par nous-mêmes).
- La modélisation originale et le moteur de contraintes basé sur Prolog que nous intégrerons dans Kotlin sous le modèle du client-serveur (notre application = le client, le serveur = notre serveur pour y gérer les fonctions Prolog) nous permet en effet de ne pas dépendre d'autres bibliothèques ou services.
- La modélisation des contraintes de groupe sont conçues par notre binôme, et les algorithmes de priorisation des résultats sont personnalisés pour notre application.
- Les appels réseaux à la base de données servent uniquement à synchroniser les données entre utilisateurs et à stocker les données sur un serveur distant que nous hébergerons.
- Le serveur basé sur Unix sera géré et configuré par nos soins afin de permettre la mise en place d'une base de données PostgreSQL. Le schéma de données sera également de notre fait. Nous y installerons également SWI-Prolog pour implémenter notre code serveur Prolog qui calcule nos contraintes.

### 📅 Calendrier / jalons :

**Décembre 2024 :**
- Apprentissage de Prolog.
- Mise en place du serveur, création de la base de données ainsi que de son schéma.
- Définition des contraintes à gérer (en termes de disponibilités, budgets, compatibilités entre participants, priorités).
- Développement de l'interface utilisateur pour saisir les contraintes.
- Mise en place CI/CD GitLab.

**Janvier 2025 :**
- Intégration de Prolog à l'application.
- Implémentation de la modélisation initiale des contraintes en Prolog et développement des premiers algorithmes pour résoudre des cas simples.
- Tests unitaires pour valider l'intégration entre Kotlin et Prolog.

**Février 2025 :**
- Développement des appels réseau pour synchroniser les contraintes entre utilisateurs.
- Ajout des fonctionnalités avancées dans Prolog (gestion de conflits, priorisation des critères choisis par l'utilisateur...).
- Affichage des résultats optimaux dans l’application (interface utilisateur pour visualiser les sélections d'activités renvoyées).
- Tests fonctionnels sur les scénarios courants d’utilisation (résolution de conflits, synchronisation réseau).

**Mars 2025 :**
- Intégration des notifications en temps réel pour informer les participants des propositions et mises à jour.
- Correction des bugs et optimisation de l'application (aussi bien au niveau interface graphique que technique).
- Tests complets (fonctionnels, réseau, Prolog).

**Avril 2025 :**
- Tests finaux et mise en place des derniers ajustements.
- Finalisation de la gestion des données (sauvegarde des activités passées pour réutilisation par exemple).
- Correction des bugs et optimisation.

**Mai 2025 :**
- Préparation de la soutenance.

### ✍️ Auteurs :
- **Evan JOFFRIN** (22102052)
- **Ali EL JAMAI** (22104439)