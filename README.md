- # Simulateur de Gestion de Trafic Urbain – 2024

  ## 🛣️ Nom du projet

  **Urban Traffic Management Simulator**
   Projet L2 Programmation – Université Paris Cité
   Groupe 2024-CB1-C

  ------

  ## 🧭 Description

  Ce projet est un **simulateur interactif de trafic urbain** développé en Java avec l’interface graphique Swing. Il permet aux utilisateurs de visualiser, simuler et gérer la circulation dans une ville fictive à travers une carte interactive.

  Fonctionnalités principales :

  - 🗺️ Génération et édition d’une **carte urbaine** (routes, intersections, bâtiments)
  - 🚗 Simulation de différents **types de véhicules** (voitures, camions, ambulances, motos)
  - 🚦 Gestion des **feux de signalisation** (manuelle ou optimisée)
  - 📊 Affichage en temps réel de **statistiques de trafic**
  - 💾 Fonctionnalités de **sauvegarde et de chargement** de cartes
  - 🧠 (Extensions possibles) Algorithmes d’optimisation automatique pour la fluidification du trafic

  ------

  ## 🖥️ Architecture du projet

  Le projet est conçu selon le patron **Modèle-Vue-Contrôleur (MVC)** :

  - **Modèle** : logique métier et données (carte, véhicules, feux, routes…)
  - **Vue** : interface graphique interactive avec Swing (`MainPanel`, `MapPanel`, etc.)
  - **Contrôleur** : gestion des événements et de la logique d’interaction (`MapEditorController`, `TraficManager`, etc.)

  ------

  ## 🎮 Modes de jeu

  - **Start New Game** : Démarre une simulation aléatoire
  - **Load Game** : Reprend une carte sauvegardée
  - **Personalised Map** : Permet à l’utilisateur de concevoir sa propre ville

  ------

  ## 🚀 Lancer le projet

  1. Clonez le dépôt :

  ```bash
  git clone git@moule.informatique.univ-paris-diderot.fr:bettouch/2024-cb1-c-secondtermproject.git
  ```

  1. Compilez et lancez l’application :

  ```bash
  cd 2024-cb1-c-secondtermproject
  javac -d bin src/**/*.java
  java -cp target/classes view.MainFrame
  ```

  

  ------

  ## 📈 Statistiques affichées

  - Temps moyen de trajet
  - Densité de circulation par route
  - Consommation estimée
  - Nombre de véhicules actifs

  ------

  ## 🧠 Possibilités d’extension

  - Ajout d’algorithmes d’optimisation des cycles de feux
  - Amélioration des comportements autonomes des véhicules
  - Export/Import de données de simulation
  - Réseau multi-villes

  ------

  ## 👥 Équipe de développement

  - BETTOUCHE Rayane
  - RADICE Roman
  - YAO Junyu 
  - ZHAN Nicolas
  - ZHANG Wenxiang

  
