# Rapport de refactoring — TaskFlow (Phase 2)

## 1. Introduction

- Université : Université du Québec en Outaouais (UQO)
- Cours : INF1763
- Projet : Mini-projet 2 — TaskFlow
- Équipe : 10
- Session : Automne 2026
- Version de référence : v1.0.0

### Objectifs

Cette phase vise à améliorer la qualité interne du code de TaskFlow tout en préservant les fonctionnalités existantes.

Les principaux objectifs sont :

- Identifier les mauvaises odeurs du code.
- Améliorer la lisibilité.
- Réduire les duplications.
- Simplifier les méthodes complexes.
- Séparer les responsabilités.
- Faciliter la maintenance.
- Vérifier l'absence de régression.

Le diagnostic initial est disponible dans le fichier `docs/diagnostic.md`.

## 2. Diagnostic initial

L'analyse du code de la version v1.0.0 a permis d'identifier plusieurs mauvaises odeurs.

| N° | Catégorie                      | Problème identifié                                   |
| --- | ------------------------------- | ------------------------------------------------------ |
| 1   | Duplication                     | Recherche des tâches et messages d'erreur répétés  |
| 2   | Duplication                     | Validation du titre à plusieurs endroits              |
| 3   | Méthodes longues               | Saisie, validation et affichage regroupés             |
| 4   | Valeurs magiques                | Valeurs numériques et chaînes utilisées directement |
| 5   | Code potentiellement inutilisé | Méthodes et valeurs de retour peu exploitées         |
| 6   | Incohérences                   | Indentation et traitements non uniformes               |
| 7   | Responsabilités mélangées    | Couplage entre interface, logique et persistance       |

Un défaut fonctionnel concernant les titres contenant un point-virgule a également été signalé.

Ce défaut est distinct des opérations de refactoring et ne doit pas être considéré comme corrigé sans validation spécifique.

## 3. Vue d'ensemble des refactorings

| Refactoring | Objectif                                           | Fichiers concernés                                                                 | Issue |
| ----------- | -------------------------------------------------- | ----------------------------------------------------------------------------------- | ----- |
| R1          | Renommer les variables peu explicites              | ConsoleUI.java                                                                      | #37   |
| R2          | Extraire des méthodes                             | ConsoleUI.java                                                                      | #38   |
| R3          | Remplacer le statut booléen par une énumération | Tache.java, Statut.java et classes associées                                       | #39   |
| R4          | Séparer les responsabilités                      | Main.java, ConsoleUI.java, GestionnaireTaches.java, GestionFichier.java, Tache.java | #40   |
| R5          | Éliminer les duplications                         | ConsoleUI.java                                                                      | #41   |
| R6          | Supprimer les validations redondantes              | GestionnaireTaches.java                                                             | #42   |

## 4. Description détaillée des refactorings

### R1 — Renommer les variables peu explicites

**Issue :** #37

**Problème :**

Certains noms de variables ne décrivaient pas suffisamment leur rôle.

**Modification :**

Les variables concernées ont été renommées pour améliorer la compréhension du code.

| Ancien nom | Nouveau nom   |
| ---------- | ------------- |
| choix      | choixMenu     |
| saisie     | saisieMenu    |
| texteDate  | texteEcheance |
| echeance   | dateEcheance  |

**Avantages :**

- Amélioration de la lisibilité.
- Compréhension plus rapide du rôle des variables.
- Facilitation de la maintenance.

**Vérifications :**

- Affichage des menus.
- Traitement des saisies.
- Affichage des informations des tâches.
- Exécution des scénarios de non-régression.

### R2 — Extraire des méthodes dans ConsoleUI

**Issue :** #38

**Pull Request :** #47

**Commit :** 805d567

**Problème :**

La méthode ajouterTache regroupait plusieurs responsabilités : saisie du titre, validation de la priorité, traitement de l'échéance et création de la tâche.

**Modification :**

Extraction de trois méthodes :

- demanderTitre()
- demanderPriorite()
- demanderEcheance()

#### Avant

Extrait du code avant le refactoring :

```java
System.out.print("\nTitre : ");
String titre = scanner.nextLine();

if (titre.trim().isEmpty()) {
    System.out.println(
        "Erreur : le titre est obligatoire."
    );
    return;
}
```

La saisie et la validation étaient directement intégrées dans ajouterTache().

#### Après

Extrait du commit 805d567 :

```java
String titre = demanderTitre();

if (titre == null) {
    return;
}

Priorite priorite = demanderPriorite();

if (priorite == null) {
    return;
}
```

La saisie du titre est désormais regroupée dans une méthode dédiée :

```java
private String demanderTitre() {

    System.out.print("Titre : ");

    String titre = scanner.nextLine();

    if (titre.trim().isEmpty()) {
        System.out.println(
            "Erreur : le titre ne peut pas être vide."
        );

        return null;
    }

    return titre;
}
```

**Avantages :**

- Réduction de la longueur de ajouterTache().
- Meilleure organisation du code.
- Séparation des traitements.
- Facilitation de la maintenance.

**Vérifications :**

- Ajout d'une tâche valide.
- Saisie d'un titre vide.
- Saisie d'une priorité valide ou invalide.
- Saisie d'une échéance valide ou invalide.

Certains messages et espacements ont été modifiés dans le commit initial. La compatibilité des sorties doit donc être contrôlée à l'aide des références de non-régression.

### R3 — Remplacer les valeurs magiques

**Issue :** #39

**Pull Request :** #43

**Commit d'intégration :** 52a6f09

**Problème :**

Le statut d'une tâche était représenté par un booléen nommé terminee.

Cette représentation rendait les états moins explicites.

#### Avant

```java
private boolean terminee;
```

```java
public boolean isTerminee() {
    return terminee;
}
```

```java
public void terminer() {
    this.terminee = true;
}
```

#### Après

Extraits du commit 7ba49fb :

```java
private Statut statut;
```

```java
public boolean isTerminee() {
    return statut == Statut.TERMINEE;
}
```

```java
public void terminer() {
    this.statut = Statut.TERMINEE;
}
```

Une énumération Statut a été introduite avec deux états :

- A_FAIRE
- TERMINEE

Le constructeur de Tache a ensuite été adapté pour recevoir directement un Statut dans le commit b7e04a1.

**Avantages :**

- Représentation explicite des états.
- Amélioration de la lisibilité.
- Meilleure cohérence du modèle métier.
- Réduction des ambiguïtés liées aux booléens.

**Vérifications :**

- Création d'une tâche à faire.
- Passage au statut terminée.
- Affichage du statut.
- Sauvegarde et rechargement.

Le format historique de sauvegarde conserve une représentation booléenne afin de maintenir la compatibilité avec les anciennes données.

### R4 — Séparer interface, logique et fichiers

**Issue :** #40

**Problème :**

Le diagnostic initial a identifié un mélange des responsabilités entre l'interface utilisateur, la logique métier et la persistance.

Cette organisation augmente le couplage entre les classes.

**Objectif du refactoring :**

Attribuer une responsabilité principale à chaque classe.

| Classe             | Responsabilité                            |
| ------------------ | ------------------------------------------ |
| Main               | Point d'entrée et initialisation          |
| ConsoleUI          | Interaction avec l'utilisateur             |
| GestionnaireTaches | Gestion des tâches et opérations métier |
| GestionFichier     | Lecture et sauvegarde des données         |
| Tache              | Représentation d'une tâche               |

**Avantages attendus :**

- Réduction du couplage.
- Séparation des responsabilités.
- Facilitation des tests.
- Amélioration de la maintenance.
- Évolution plus indépendante des composants.

**Vérifications associées :**

- Démarrage de l'application.
- Chargement des tâches.
- Ajout et modification des tâches.
- Gestion des échéances.
- Sauvegarde et rechargement.
- Traitement des erreurs de lecture.

Le refactoring R4 a été complété le 4 décembre 2026 par Brian Kelome.

- Issue : #40.
- Branche : refactor/R4-separation-responsabilites.
- Commit : ff3301a.
- Pull Request : #86.
- Commit de fusion : 04edced.
- Branche de destination : release/v1.1.0.

La correction transfère les affichages de démarrage de Main.java vers ConsoleUI.java. Main conserve l'initialisation, le chargement et la journalisation technique.

Trois méthodes ont été introduites dans ConsoleUI :

- afficherBienvenue()
- afficherResultatChargement(int nombre)
- afficherErreurChargement()

Avant le refactoring, Main utilisait directement System.out.println. Après le refactoring, Main délègue ces affichages à ConsoleUI.

Validation sur macOS le 4 décembre 2026 :

- Compilation Maven : BUILD SUCCESS.
- Tests JUnit : 10/10.
- Scénarios de non-régression : 9/9.
- Aucun appel System.out dans Main.java.

La séparation des responsabilités existait déjà partiellement dans v1.0.0. Cette correction complète cette architecture sans modifier les sorties couvertes par les tests.

### R5 — Éliminer les duplications

**Issue :** #41

**Pull Request :** #46

**Commit :** 26682e4

**Commit d'intégration :** ffaceff

**Problème :**

La recherche d'une tâche et l'affichage du message d'erreur étaient répétés dans plusieurs méthodes de ConsoleUI.

Le formatage des échéances était également dupliqué.

#### Avant

```java
Tache tache =
        gestionnaire.trouverTache(id);

if (tache == null) {

    System.out.println(
        "Erreur : aucune tâche ne correspond à l'identifiant "
                + id + "."
    );

    return;
}
```

Ce traitement était répété dans trois méthodes.

#### Après

```java
Tache tache = trouverTacheOuAfficherErreur(id);

if (tache == null) {
    return;
}
```

La recherche et le message d'erreur sont centralisés :

```java
private Tache trouverTacheOuAfficherErreur(int id) {

    Tache tache = gestionnaire.trouverTache(id);

    if (tache == null) {

        System.out.println(
            "Erreur : aucune tâche ne correspond à l'identifiant "
                    + id + "."
        );
    }

    return tache;
}
```

Une seconde méthode centralise le formatage des échéances :

```java
private String formaterEcheance(Tache tache) {

    return tache.getEcheance() == null
            ? "Aucune"
            : tache.getEcheance().toString();
}
```

**Avantages :**

- Réduction des duplications.
- Centralisation des traitements communs.
- Uniformisation des messages d'erreur.
- Facilitation des corrections futures.

**Vérifications :**

- Recherche d'un identifiant valide.
- Recherche d'un identifiant inexistant.
- Modification de la priorité.
- Définition d'une échéance.
- Modification d'une échéance.
- Retrait d'une échéance.
- Affichage d'une tâche sans échéance.

Le scénario de référence 08_gerer_echeance.txt permet notamment de vérifier les opérations relatives aux échéances.

### R6 — Supprimer le code redondant

**Issue :** #42

**Pull Request :** #45

**Commit d'intégration :** a3019f3

**Problème :**

La validation du titre était réalisée à plusieurs endroits, notamment dans GestionnaireTaches et dans le constructeur de Tache.

L'analyse n'a pas identifié de code mort évident nécessitant une suppression importante.

Le refactoring a donc porté sur une validation redondante.

#### Avant

```java
if (titre == null || titre.trim().isEmpty()) {
    throw new IllegalArgumentException(
        "Le titre est obligatoire."
    );
}

if (priorite == null) {
    throw new IllegalArgumentException(
        "La priorité est obligatoire."
    );
}
```

#### Après

```java
if (priorite == null) {
    throw new IllegalArgumentException(
        "La priorité est obligatoire."
    );
}
```

La validation redondante du titre a été supprimée de GestionnaireTaches.

Le contrôle du titre reste assuré par les autres composants concernés.

**Avantages :**

- Réduction des validations dupliquées.
- Simplification de la méthode ajouterTache().
- Réduction des risques de divergence entre les validations.

**Vérifications :**

- Ajout d'une tâche valide.
- Rejet d'un titre vide.
- Validation de la priorité.
- Conservation du comportement attendu.

## 5. Tests de non-régression

### Objectif

Les tests de non-régression permettent de vérifier que les modifications internes ne provoquent pas de changements involontaires dans le comportement de TaskFlow.

### Méthode

1. Conserver la version v1.0.0 comme référence.
2. Préparer des scénarios de saisie.
3. Exécuter les scénarios.
4. Capturer les sorties de l'application.
5. Comparer les résultats aux références.
6. Identifier et corriger les différences non souhaitées.

### Scénarios

| N° | Fonctionnalité vérifiée         |
| --- | ---------------------------------- |
| 01  | Affichage d'une liste vide         |
| 02  | Ajout d'une tâche                 |
| 03  | Ajout avec priorité et échéance |
| 04  | Gestion des saisies invalides      |
| 05  | Affichage de plusieurs tâches     |
| 06  | Modification du statut             |
| 07  | Modification de la priorité       |
| 08  | Gestion des échéances            |
| 09  | Sauvegarde et rechargement         |

### Exécution sous macOS et Linux

```bash
bash verification/rejouer.sh
```

### Exécution sous Windows

```powershell
.\verification\rejouer.ps1
```

### Références

Les références historiques sont conservées dans :

```text
verification/references/
```

Les références actualisées après l'ajout volontaire de l'export Excel sont disponibles dans :

```text
verification/references-v1.1.0/
```

L'ajout de l'option Excel constitue une évolution fonctionnelle et non un refactoring.

### Résultats

Les vérifications locales du 3 décembre 2026 ont confirmé la réussite des neuf scénarios sur neuf après les intégrations disponibles à cette date.

Une nouvelle exécution doit être réalisée après les dernières intégrations afin de valider la version destinée à la livraison.

## 6. Problèmes rencontrés et solutions

| Problème                                      | Cause                                         | Solution                                                   |
| ---------------------------------------------- | --------------------------------------------- | ---------------------------------------------------------- |
| Seulement huit scénarios exécutés           | Extension .txt absente pour la référence 03 | Renommage du fichier                                       |
| Caractères accentués incorrects sous Windows | Différences d'encodage                       | Configuration UTF-8                                        |
| Différences de fins de ligne                  | Compatibilité CRLF et LF                     | Adaptation des scripts de vérification                    |
| Conflits de fusion                             | Modifications concurrentes dans ConsoleUI     | Comparaison et résolution des conflits                    |
| Conflit dans le rapport de refactoring         | Deux versions du même document               | Conservation et consolidation des informations pertinentes |

La résolution des problèmes de compatibilité a permis d'améliorer la reproductibilité des vérifications.

## 7. Traçabilité Git

| Refactoring | Issue | Pull Request | Commit       |
| ----------- | ----- | ------------ | ------------ |
| R1          | #37   | #44          | 126381e      |
| R2          | #38   | #47          | 805d567      |
| R3          | #39   | #43          | 52a6f09      |
| R4 | #40 | #86 | ff3301a |
| R5          | #41   | #46          | 26682e4      |
| R6          | #42   | #45          | a3019f3      |

### Liens vers les issues

- [R1 — Renommage](../../issues/37)
- [R2 — Extraction de méthodes](../../issues/38)
- [R3 — Valeurs magiques](../../issues/39)
- [R4 — Séparation des responsabilités](../../issues/40)
- [R5 — Élimination des duplications](../../issues/41)
- [R6 — Suppression du code redondant](../../issues/42)

### Liens vers les Pull Requests identifiées

- [PR #44 — R1](../../pull/44)
- [PR #47 — R2](../../pull/47)
- [PR #43 — R3](../../pull/43)
- [PR #46 — R5](../../pull/46)
- [PR #45 — R6](../../pull/45)

### Organisation du travail

Les modifications ont été organisées à l'aide des mécanismes suivants :

- Issues GitHub.
- Branches de travail.
- Commits descriptifs.
- Pull Requests.
- Relecture des modifications.
- Résolution des conflits.
- Tests de non-régression.
- Intégration dans main.

## 8. Bilan de la qualité du code

| Critère         | Situation initiale          | Amélioration apportée                        |
| ---------------- | --------------------------- | ---------------------------------------------- |
| Lisibilité      | Noms parfois peu explicites | Renommage des variables                        |
| Complexité      | Méthodes longues           | Extraction de méthodes                        |
| Modèle métier  | Statut booléen             | Énumération Statut                           |
| Responsabilités | Couplage identifié         | Séparation des responsabilités à documenter |
| Duplication      | Traitements répétés      | Méthodes communes                             |
| Validation       | Contrôles redondants       | Simplification des validations                 |
| Vérification    | Risques de régression      | Scénarios reproductibles                      |

## 9. Limites et améliorations futures

Les refactorings ne prétendent pas supprimer toutes les mauvaises odeurs identifiées.

Certains points peuvent encore être améliorés :

- Gestion des caractères séparateurs dans les titres.
- Uniformisation complète des validations.
- Réduction supplémentaire du couplage.
- Ajout de tests unitaires automatisés.
- Documentation des références Git manquantes.
- Vérification finale après toutes les intégrations.

## 10. Conclusion

La phase de refactoring a permis d'améliorer la structure interne de TaskFlow.

Les modifications documentées concernent principalement la lisibilité, l'extraction de méthodes, la représentation des états, la séparation des responsabilités, la réduction des duplications et la simplification des validations.

Les exemples avant et après sont issus de l'historique Git du projet.

Les tests de non-régression constituent un mécanisme essentiel pour vérifier la conservation des fonctionnalités existantes.

Cette phase prépare également les évolutions suivantes du mini-projet, notamment la migration Maven, la journalisation, l'export Excel et la distribution sous forme de JAR autonome.
