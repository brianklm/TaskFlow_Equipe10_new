# Rapport de refactoring – TaskFlow (Phase 2)



## 2. Vue d'ensemble

| Refactoring  | Objectif | Fichiers touchés |
|-------------|----------|------------------|
| R1  | Renommer les variables peu explicites | ConsoleUI.java |
| R2 | Extraire des méthodes dans ConsoleUI | ConsoleUI.java |
| R3 | Remplacer les valeurs magiques (booléen `terminee` → enum `Statut`) | Tache.java, Statut.java, GestionFichier.java, GestionnaireTaches.java, ConsoleUI.java |
| R4 | Séparer interface, logique et fichiers | Main.java, ConsoleUI.java, GestionnaireTaches.java, GestionFichier.java, Tache.java |
| R5  | Éliminer les duplications | ConsoleUI.java |
| R6  | Supprimer le code mort ou simplifier | GestionnaireTaches.java |



## 3. Détail des refactorings

### R1 – Renommer les variables et méthodes (Issue #37)

**Problème** : certains noms ne décrivaient pas assez le rôle de la variable.

**Modification** (ConsoleUI.java) :

| Ancien nom | Nouveau nom |
|------------|-------------|
| choix | choixMenu |
| saisie | saisieMenu |
| texteDate | texteEcheance |
| echeance | dateEcheance |


**Avantages :**

* Amélioration de la lisibilité du code.

* Compréhension plus rapide du rôle des variables.

* Facilitation de la maintenance et des modifications futures.

**Tests effectués :**

* Exécution des scénarios de tests existants.

* Vérification de l'affichage des menus et des informations des tâches.

* Vérification que le renommage n'a pas modifié le comportement de l'application


### R2 – Extraire des méthodes dans ConsoleUI (Issue #7)

**Problème** : `ajouterTache` regroupait trop de traitements.

**Modification** : extraction de `demanderTitre()`, `demanderPriorite()` et
`demanderEcheance()`.

**Avantages :**

* Réduction de la longueur de la méthode ajouterTache().

* Meilleure organisation du code.

* Réutilisation des traitements extraits.

* Facilitation de la lecture et de la maintenance.

**Tests effectués :**

* Vérification de l'ajout d'une tâche avec un titre valide.

* Vérification de la saisie d'une priorité et d'une échéance valide.

* Vérification du traitement des saisies invalides.

* Exécution des scénarios de tests de l'application.

### R3 – Remplacer les valeurs magiques (Issue #8)

**Problème** : le statut d'une tâche était un booléen `terminee`.

**Modification** : nouvelle énumération `Statut` (`A_FAIRE`, `TERMINEE`).
Le constructeur de `Tache` reçoit un `Statut` au lieu d'un booléen.

**Avantages :**

* Utilisation de valeurs explicites grâce à l'énumération Statut.

* Amélioration de la lisibilité du code.

* Réduction des risques d'erreurs liés à l'utilisation de booléens.

* Meilleure représentation des états possibles d'une tâche.

**Tests effectués :**

* Vérification de la création d'une tâche avec le statut A_FAIRE.

* Vérification du passage au statut TERMINEE.

* Vérification de la sauvegarde et du chargement des statuts.

##  R4 - Séparer interface, logique et fichiers

**Problème :** le mélange des responsabilités entre l'interface utilisateur, la logique métier et la gestion des fichiers, entraînant un fort couplage entre les classes
**modificaitions :** les classes suivante ont été modifier pour  séparer les responsabilités : ``Main.java``, ``ConsoleUI.java``, ``GestionnaireTaches.java``, ``GestionFichier.java`` et ``Tache.java``

**Avantages :**

* Séparation claire des responsabilités entre les différentes classes.

* Réduction du couplage entre l'interface utilisateur et la persistance.

* Facilitation des tests et de la maintenance.

* Possibilité de faire évoluer une partie de l'application sans modifier inutilement les autres.

**Tests effectués :**

* Vérification du démarrage de l'application.

* Vérification du chargement des tâches.

* Vérification de l'ajout, de la modification et de la suppression d'une échéance.

* Vérification de la sauvegarde et du rechargement des données.

* Vérification du comportement de l'application en cas de fichier absent ou illisible.




### R5 – Éliminer les duplications (Issue #10)

**Problème** : mêmes blocs répétés dans `ConsoleUI`.

**Modification** :
- `trouverTacheOuAfficherErreur(int id)` : recherche d'une tâche et message si
  elle n'existe pas.
- `formaterEcheance(Tache tache)` : affichage de l'échéance.

**Avantages :**

* Réduction de la répétition du code.

* Centralisation des traitements communs.

* Facilitation des corrections et de la maintenance.

* Uniformisation des messages d'erreur et de l'affichage des échéances.

### R6 – Supprimer le code mort ou simplifier (Issue #42)

**Analyse** : `ConsoleUI`, `GestionnaireTaches`, `Tache` et `Priorite` ont été
examinés. La plupart des méthodes et validations sont nécessaires, aucun code
mort évident n'a été trouvé.

**Modification** (GestionnaireTaches.java) : suppression de la validation du
titre dans `ajouterTache`, déjà effectuée dans le constructeur de `Tache`.

```java
if (titre == null || titre.trim().isEmpty()) {
    throw new IllegalArgumentException("Le titre est obligatoire.");
}
```

La validation de la priorité est conservée, car elle reste nécessaire.

**Résultat** : moins de duplication, méthode plus simple, garanties conservées
(le titre reste contrôlé dans `Tache` et dans `ConsoleUI.ajouterTache`).

## 4. Problèmes rencontrés et résolution

| Problème | Cause | Résolution |
|---|---|---|
| `rejouer.sh` exécutait 8 scénarios au lieu de 9. | La référence du scénario 03 ne comportait pas l'extension `.txt`. | Renommage du fichier pour ajouter l'extension `.txt` (PR #48). |
| Accents remplacés par des carrés dans les différences. | Encodage par défaut de Java sous Windows. | Lancement de Java avec `-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8`. |
| Certains scénarios échouaient sous Windows avant même l'application des refactorings. | Problème de compatibilité lié à l'environnement Windows, notamment à la gestion des fins de ligne (CRLF). | Adaptation de la configuration de vérification sous Windows, suivie d'une nouvelle exécution des neuf scénarios. |



Les refactorings R1 à R6 rendent le code plus lisible et mieux organisé sans
changer le comportement pour l'utilisateur.