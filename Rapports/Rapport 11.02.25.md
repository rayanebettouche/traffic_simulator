# Rapport du 11/02/2025

## Contributions de chaque membre du groupe CB1C

### Rayane
- Implémentation de `RoadView` pour représenter la vue des routes.
- Implémentation partielle de `MapView` pour représenter la ville.
- Implémentation de `IntersectionView` pour représenter les intersections.
- Création du `MainPanel`, qui contient un `MapPanel` et un panneau de statistiques.
**A faire la semaine prochaine **:afficher les models dans la maps et faire bouger les vehicules si c'est possible et implementer les fonctions de transition entre les paneau d'accueil et le paneau du jeu, et aussi essyer les fonctions de zoom-in et zoom-out implementé déja cette semaine.

### Roman
- Ajout de nouveaux véhicules : camion, moto, ambulance, voiture de sport.
- Création de la classe `Path` pour gérer le chemin des véhicules.
- Création de la classe `TrafficManager` pour gérer le trafic dans la ville.
- Ajout de nouvelles fonctions dans `Véhicule` et `CityMap` pour le déplacement des véhicules.
- **À continuer la semaine prochaine** : génération d'un `Path` avec un point de départ et un point d'arrivée.

### Junyu
- Réécriture de `CityMap.java` : `CityMap` ne crée plus de cartes basées sur des grilles.
- Création de `Point.java` pour le mouvement des véhicules.

### Wenxiang
*(Aucune contribution spécifiée pour cette semaine.)*

### Nicolas
- Ajout du modèle des bâtiments avec `Buildings.java` qui est une classe abstraite
- Création des modèles de différents bâtiments `Mall.java` `School.java` `Hospital.java` `IndustrialBuilding` dérivées de `Buildings.java`
- Ajout des bâtiments dans `CityMap.java`
- **A faire la semaine prochaine** : Commencer à implémenter les statistiques (model + view)