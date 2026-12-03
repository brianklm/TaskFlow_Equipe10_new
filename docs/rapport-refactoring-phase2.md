# Rapport de refactoring – TaskFlow (Phase 2)



## 2. Vue d'ensemble

| Refactoring  | Objectif | Fichiers touchés |
|-------------|----------|------------------|
| R1  | Renommer les variables peu explicites | ConsoleUI.java |
| R2 | Extraire des méthodes dans ConsoleUI | ConsoleUI.java |
| R3 | Remplacer les valeurs magiques (booléen `terminee` → enum `Statut`) | Tache.java, Statut.java, GestionFichier.java, GestionnaireTaches.java, ConsoleUI.java |
| R4 | Séparer interface, logique et fichiers | ___ |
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

**Résultat** : code plus lisible, surtout autour des menus et des saisies.



### R2 – Extraire des méthodes dans ConsoleUI (Issue #7)

**Problème** : `ajouterTache` regroupait trop de traitements.

**Modification** : extraction de `demanderTitre()`, `demanderPriorite()` et
`demanderEcheance()`.


### R3 – Remplacer les valeurs magiques (Issue #8)

**Problème** : le statut d'une tâche était un booléen `terminee`.

**Modification** : nouvelle énumération `Statut` (`A_FAIRE`, `TERMINEE`).
Le constructeur de `Tache` reçoit un `Statut` au lieu d'un booléen.



### R5 – Éliminer les duplications (Issue #10)

**Problème** : mêmes blocs répétés dans `ConsoleUI`.

**Modification** :
- `trouverTacheOuAfficherErreur(int id)` : recherche d'une tâche et message si
  elle n'existe pas.
- `formaterEcheance(Tache tache)` : affichage de l'échéance.

**À vérifier** : identifiant valide et inexistant, tâche sans échéance,
définition, modification et retrait d'une échéance. Scénario de référence
principal : `08_gerer_echeance.txt`.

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
|----------|-------|------------|
| `rejouer.sh` exécutait 8 scénarios au lieu de 9 | Référence 03 sans extension `.txt` | Renommage (PR #48) |
| Accents remplacés par des carrés dans les différences | Encodage par défaut de Java sous Windows | Lancement avec `-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8` |
| Scénarios en échec sur Windows avant tout refactoring | ___ (CRLF des références, ou autre) | Certains scénarios échouaient sous Windows avant même l'application des refactorings. | Problème de compatibilité lors de l'exécution du script de vérification sous Windows. | Correction de la configuration de vérification sous Windows, suivie d'une nouvelle exécution des neuf scénarios afin de confirmer leur bon fonctionnement |





Les refactorings R1 à R6 rendent le code plus lisible et mieux organisé sans
changer le comportement pour l'utilisateur.