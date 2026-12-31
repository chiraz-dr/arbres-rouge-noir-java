# Arbres rouge-noir en Java

Implémentation en Java d'une **collection** basée sur les **arbres rouge-noir (ARN)**, comparée à un **arbre binaire de recherche (ABR)** classique, avec 76 tests unitaires et une étude de performance.

> Projet universitaire – Licence informatique, 3e année, Université Le Havre Normandie, 2026. Code réalisé en binôme, rapport individuel.

## Le principe

Un ABR range les petites clés à gauche et les grandes à droite. Sa forme dépend de l'ordre d'arrivée des clés : si elles arrivent dans l'ordre (1, 2, 3…), il devient une liste et toutes les opérations coûtent **O(n)**.

Un ARN est un ABR qui **se rééquilibre tout seul** grâce à des couleurs (rouge ou noir), des recoloriages et des rotations. Sa hauteur reste toujours inférieure à 2 log₂(n + 1), donc la recherche, l'ajout et la suppression sont en **O(log n) dans tous les cas**.

## Ce que contient le projet

- **`ABR<E>` et `ARN<E>`** : deux collections génériques qui héritent d'`AbstractCollection`, avec l'ordre naturel ou un `Comparator`.
- `add`, `contains`, `remove` et `clear` réécrits pour descendre dans l'arbre au lieu de tout parcourir.
- Un **itérateur** qui parcourt les clés dans l'ordre et permet de supprimer pendant le parcours (`it.remove()`).
- Pour l'ARN : les **rotations**, la réparation après ajout (`ajouterCorrection`) et après suppression (`supprimerCorrection`), et une **sentinelle** à la place des `null`.
- Une méthode `estUnARN()` qui vérifie les cinq propriétés rouge-noir.

## Tests

**76 tests JUnit 4** (32 pour l'ABR, 44 pour l'ARN), qui passent tous :

- cas limites : arbre vide, un seul élément, doublons, suppression d'une feuille, d'un nœud à un ou deux fils, de la racine ;
- itérateur et exceptions ;
- 20 000 opérations au hasard comparées à une `ArrayList` de référence ;
- pour l'ARN, vérification des cinq propriétés après chaque ajout et chaque suppression.

## Résultats

Le programme `Mesures.java` construit un ABR et un ARN de 1 000 à 1 000 000 clés, puis mesure le temps de construction et de recherche.

**Clés dans l'ordre (pire cas de l'ABR)** : l'ABR devient une liste et son temps grandit comme n². Avec 50 000 clés, il est **726 fois plus lent** que l'ARN pour la construction, et l'ARN construit un million de clés en 69 ms.

**Clés mélangées (cas moyen)** : les deux arbres ont des temps très proches. L'ARN ne coûte presque rien de plus et protège contre le pire cas.

Tous les chiffres, les courbes et leur analyse sont dans le rapport : `Rapport_ARN.pdf`.

## Fichiers

| Fichier | Rôle |
|---|---|
| `ABR.java` | arbre binaire de recherche |
| `ARN.java` | arbre rouge-noir |
| `Mesures.java` | étude de performance |
| `ABRTest.java`, `ARNTest.java` | tests unitaires JUnit 4 |
| `courbes.gp` | script gnuplot qui trace les courbes |
| `Rapport_ARN.pdf` | rapport du TP |

## Lancer le projet

```bash
# compiler et lancer l'étude de performance
javac ABR.java ARN.java Mesures.java
java Mesures > resultats.txt

# tracer les courbes (avec gnuplot)
gnuplot courbes.gp
```
