# Rapport du 18/02/2025

## Contributions de chaque membre du groupe CB1C

### Rayane
- Modification de la méthode drawMap pour dessiner les intersections et les routes.
- Ajout de méthode dans Intersection et Road.

### Roman
- Implementation de plusieurs méthode pour créer un chemin d'un point de départ à un point d'arrivé: 
  - Méthode 1: Parcours de tous les chemin possible puis séléction du chemin (premier chemin pour l'instant)
  - Méthode 2: Parcours du chemin le moins long en longueur avec dijkstra (on pourra modifier pour changer la métrique de distance (temps, etc))
  - Methode 3: Parcours de tous les chemin possible puis séléction d'un chemin aléatoire parmis tous ceux possible.
  - Méthode 4: Parcours aléatoire d'un chemin a partir d'un point de départ et d'un nombre d'interception a parcourir (Point d'arriver non fixe).
- Implementation de la création de point aléatoire sur la map.


### Junyu
- Ajouté quelques règles de passage aux intersections.
 - L'ambulance passe en premier.
 - Les véhicules tournant à gauche doivent céder le passage aux véhicules allant tout droit.
 - Si un véhicule se trouve à droite, il faut le laisser passer en premier.

### Wenxiang
- Implementation of Interaction of vehicles and Traffic lights
- Modified data types in Intersection and Roads to adapt to the view representation.
- Added .gitignore

### Nicolas
- Implémentation de `Statistics.java` dans model contenant les stats suivantes:
  - Distance moyenne et total parcourue par les véhicules
  - Temps moyen et total pris par les véhicules pour parcourir la ville
  - Consommation de carburant moyen et total des véhicules
  - Temps moyen et total d'attente aux feux des véhicules
  - Vitesse moyenne des véhicules
  - Routes contenant des embouteillages
  - Temps pris pour parcourir une route

- Ajout des stats dans `StatisticsPanel.java` dans view qui permet d'afficher les stats dans l'interface du jeu