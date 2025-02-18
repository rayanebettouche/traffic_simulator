# Rapport du 04/02/2025

## Contributions de chaque membre du groupe CB1C

### Rayane
- Implémentation de la fenêtre du jeu.
- Recherche de quelques ressources graphiques pour l'interface.

### Roman
- Ajout des fichiers `Vehicles.java`, `Car.java` et `Direction.java`.
- Création d'un prototype des classes `Véhicules` et d'un exemple d'instance `Car`.
- Le véhicule peut avancer sur la route, changer de route ou être derrière un autre véhicule.
- `Car` est un exemple d'instance de véhicule avec des paramètres proches d'une vraie voiture.
- `Direction` est une `enum` contenant quatre directions : nord, sud, ouest, est.

### Junyu
- Ajout des fichiers `CityMap.java` et `MapElements.java`.
- La carte est construite à partir d'un fichier `.txt` supplémentaire permettant de générer différentes cartes en fonction de son contenu.

### Wenxiang
- Implémentation des classes `Road` et `Intersection`.
- Connexion de la structure de données du graphe en utilisant une liste d'adjacence.
- Implémentation de tests pour `Road` et `Intersection`.

### Nicolas
- Ajout du fichier `WelcomePanel.java`, qui permet de créer et d'afficher un menu contenant plusieurs boutons :
  - Un bouton pour commencer une nouvelle partie.
  - Un bouton pour continuer une partie existante.
  - Un bouton pour quitter le jeu.
- Initiation du diagramme des classes.

## Objectifs pour la semaine prochaine
- Ajout de nouveaux véhicules.
- Mouvements des véhicules dans la ville (d'un point A à un point B).
- Modélisation des bâtiments.
- Implémentation des feux de signalisation.
- Implémentation du `MainPanel` du jeu.
- Détection des autres voitures sur la route.
