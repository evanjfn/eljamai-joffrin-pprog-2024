# 📅 Projet long 2024-2025 - M1 Informatique
## ActivIdeas : Une application de gestion d'idées d'activités de groupe

### 🔍 Problématique

Il nous est tous déjà arrivés de sortir à plusieurs, et de ne pas savoir où manger le soir... de longs débats à n'en plus finir, chacun mettant en valeur son point de vue (goûts, budget, distance...).

Nous avons tous déjà été confrontés à l'organisation d'un voyage entre amis et à mettre du temps à se décider sur la date, la destination, le programme de nos journées...

Nous proposons ainsi une solution à ce problème : une application mobile **Android**, **ActivIdeas**.

Son principe ? Vous proposer des idées d'activités selon vos goûts et votre historique. Un seul mot pour la décrire : **"collaborative"**. Avec un système de votes, chacun pourra participer à choisir une sortie, le tout avec des dates et un budget défini à l'avance.

### 🎯 Objectifs

**L'objectif principal du projet** est avant tout d'offrir une application intuitive pour organiser des événements en groupe, avec un système de gestion des participants, des votes et des dépenses partagées, en réseau (avec une base de données).

**Les objectifs intermédiaires :**
- 📱 Création de l'interface, configuration d'une base de données SQL sur un serveur distant.
- 🗳️ Permettre la création d'événements en groupe avec un système de vote pour choisir les activités et les dates.
- 💰 Intégration d'une fonctionnalité de gestion des dépenses partagées pour que chacun puisse maîtriser son budget.
- 📅 Proposer une interface simple permettant de suivre les événements planifiés via un calendrier partagé.
- 🎲 L'ajout d'une fonctionnalité de suggestion d'activités personnalisées pour le groupe en fonction des événements passés ou des préférences enregistrées localement.

**Les objectifs supplémentaires :**
- 🔔 Des notifications en temps réel pour alerter les participants des résultats de vote ou des nouveaux événements créés.
- 📍 L'utilisation d'un historique réel des lieux fréquentés avec la position GPS de l'appareil.

### 🧪 Testabilité

- ✅ Tests unitaires pour vérifier la création d'événements, la gestion des participants et les calculs de partage des dépenses.
- 🧩 Tests fonctionnels pour s'assurer que les votes sont bien enregistrés et que les résultats sont visibles par tous les participants.
- 🔄 Tests d'intégration continue via les CI/CD de GitLab afin de valider chaque push.

### 🌟 Originalité du projet

Notre application **ActivIdeas** se distingue par :
- Sa capacité à organiser facilement des événements en groupe avec des fonctionnalités natives pour gérer les participants, les votes et les dépenses, sans avoir besoin d'API externes pour l'essentiel des fonctionnalités.
- Son efficacité et la simplicité, tout en offrant des suggestions d'activités basées sur une base de données remplie par l'utilisateur.
- Le fait que l'approche est originale dans sa gestion en temps réel des votes et des résultats d'événements, tout en restant flexible, avec une synchronisation via un serveur externe sans être un simple "collage" d'API.

### ❓ Pourquoi ce n'est pas qu'un collage d'API ?

L'application est conçue pour fonctionner en grande partie sans dépendance à des API externes. Les principales fonctionnalités (création d'événements, gestion des votes, suivi des dépenses) sont gérées en local, et seules les opérations réseau pour synchroniser les données entre utilisateurs sont externalisées vers un serveur. L'intégration réseau est gérée en interne et non via des services tiers, garantissant que l'application reste majoritairement indépendante.

De plus, le serveur basé sur Unix sera géré et configuré par nos soins afin de permettre la mise en place d'une base de données PostgreSQL. Le schéma de données ainsi que les algorithmes de suggestions que nous pourrons faire seront également de notre fait.

### 📅 Calendrier / jalons :

**Novembre 2024 :**
- Mise en place du serveur, création de la base de données ainsi que de son schéma.
- Développement de l'interface utilisateur pour la création et le suivi des événements.

**Décembre 2024 - Janvier 2025 :**
- Implémentation des appels réseau pour synchroniser les événements et les votes entre plusieurs utilisateurs.
- Développement des fonctionnalités de gestion des dépenses en groupe.
- Tests unitaires et fonctionnels.

**Février 2025 :**
- Intégration des notifications en temps réel pour informer les participants des nouveaux événements ou des résultats de vote.
- Finalisation de la gestion des suggestions d'activités.

**Mars 2025 :**
- Tests complets (fonctionnels, réseau, performances).
- Correction des bugs et optimisation.

**Avril 2025 :**
- Tests finaux et mise en place des derniers ajustements.

**Mai 2025 :**
- Préparation de la soutenance.

### ✍️ Auteurs :
- **Evan JOFFRIN** (22102052)
- **Ali EL JAMAI** (22104439)