# Wa-Tor

Des thons et des requins vivent sur une planète recouverte d'eau. Les thons se déplacent et se reproduisent, les requins les mangent, se reproduisent aussi et meurent de faim.

## Lancement

Pour lancer l'application, exécuter la commande suivante :

```
mvn javafx:run
```

Pendant la simulation, les touches suivantes sont disponibles :

| Touche | Action |
| --- | --- |
| Espace | Met en pause ou relance |
| Échap | Quitte |

## Tests

Pour lancer les tests, exécuter la commande suivante :

```
mvn test
```

## Classes

### Package `model`

- `Animal` : Classe abstraite commune aux thons et aux requins. Elle contient le déroulement d'un tour (se déplacer, mourir de faim, se reproduire) et laisse les subclasses décider où aller.
- `Tuna` : Un thon. Il va vers une case voisine vide et se reproduit tous les 3 tours.
- `Shark` : Un requin. Il mange un thon voisin s'il y en a un, sinon il va vers une case vide. Il se reproduit tous les 10 tours et meurt après 3 tours sans manger.
- `Ocean` : La grille des cases. Elle place, déplace et retire les animaux, donne les voisines d'une case en tenant compte du fait que la mer n'a pas de bord, et compte les animaux.
- `Simulation` : Crée la mer de départ (30 % de thons, 3 % de requins), fait jouer chaque tour dans un ordre tiré au hasard, gère la pause et garde l'historique des 300 derniers tours.
- `Position` : Une case, donnée par sa ligne et sa colonne.
- `Census` : Les nombres d'un tour (thons, requins, cases vides).
- `Species` : L'espèce d'un animal, utilisée seulement pour compter et pour choisir la couleur dans la view.

### Package `view`

- `Main` : Ouvre la fenêtre en plein écran, gère le clavier et joue 10 tours par seconde.
- `OceanRenderer` : Dessine la mer et les animaux sur un `Canvas`.
- `StatsPanel` : Le panneau de droite avec les compteurs et le graphique des deux populations.

## Choix de conception

### Séparation entre le model et la view

Le model ne dépend pas de JavaFX. Un animal ne connaît que sa position et ses compteurs, et c'est la view qui choisit sa couleur.

### Polymorphisme plutôt que tests de type

Il n'y a ni `instanceof` ni test sur le type d'un animal. Le tour d'un animal est écrit une seule fois dans `Animal.act`, et chaque subclass override seulement ce qui change : La case visée (`chooseTarget`), la durée de reproduction, le bébé créé et la famine (`isStarving`, qui vaut toujours `false` pour un thon). Pour chasser, un requin cherche une voisine qui contient une proie avec `isPrey()`, il ne demande pas « es-tu un thon ? ». Pour ajouter une espèce, il suffirait d'ajouter une subclass d'`Animal`.

L'enum `Species` sert uniquement aux statistiques et aux couleurs. Les comptages passent par `Collectors.groupingBy`, sans `if` ni `switch`.

### Déroulement d'un tour

À chaque tour, `Simulation` prend la liste des animaux présents au début du tour et la mélange. Un bébé né pendant le tour n'est pas dans la liste, et un thon mangé avant son tour est mort, donc il est sauté. Aucun animal ne joue deux fois.

### Constantes

Les nombres du sujet sont des constantes nommées, chacune écrite une fois : Durées de reproduction et de famine dans `Tuna` et `Shark`, proportions de départ et longueur de l'historique dans `Simulation`, taille des cases et vitesse d'affichage dans `Main`.
