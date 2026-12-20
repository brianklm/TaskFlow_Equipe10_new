# TaskFlow — Flux de tâches

Application Java en console pour gérer une liste de tâches (priorité, échéance et statut), avec sauvegarde locale, journalisation et exportation au format Excel.

**Cours :** INF1763 — Mini-projet 3 — Automne 2026
**Équipe :** n° 10 — Université du Québec en Outaouais
**Version :** 1.2.0

## Équipe

| Membre                           | Responsabilité de coordination          |
| -------------------------------- | ---------------------------------------- |
| Kelome Mamondé Brian            | Dépôt et intégrations                 |
| Trabant Christ Emmanuel          | Vérifications                           |
| Kolié Odile Haoussa             | Documentation                            |
| Touré Karim                     | Backlog et projets GitHub                |
| Agoua Sopie Doryne Marie-Noëlle | Suivi des itérations et rétrospectives |

**Dépôt :** https://github.com/brianklm/TaskFlow_Equipe10_new

## Fonctionnalités prévues (User Stories)

| US    | Description                                                     |
| ----- | --------------------------------------------------------------- |
| US-01 | Afficher le menu et quitter proprement                          |
| US-02 | Ajouter une tâche avec valeurs par défaut                     |
| US-03 | Ajouter une tâche avec priorité et échéance                 |
| US-04 | Refuser un ajout invalide et permettre de corriger ou d'annuler |
| US-05 | Afficher la liste des tâches                                   |
| US-06 | Afficher un message pour une liste vide                         |
| US-07 | Marquer une tâche comme terminée                              |
| US-08 | Signaler une tâche déjà terminée ou un identifiant inconnu  |
| US-09 | Modifier la priorité d'une tâche                              |
| US-10 | Attribuer ou modifier l'échéance d'une tâche                 |
| US-11 | Retirer l'échéance d'une tâche                               |

Le statut de chaque US est suivi dans les issues GitHub. Une fonctionnalité n'est considérée comme terminée qu'après vérification de ses critères d'acceptation.

### Évolutions du mini-projet 2

- Refactoring du code existant.
- Mise en place des tests de non-régression.
- Migration vers Maven.
- Journalisation avec SLF4J et Logback.
- Exportation des tâches au format Excel avec Apache POI.
- Génération d'un JAR exécutable autonome avec Maven Shade.

## Configuration de l'environnement

Avant de lancer le JAR, configurer les variables d'environnement.

Exemple de test sous macOS et Linux :

    export APP_ENV=dev
    export RAPPORTS_CLE=fictif

Exemple de test sous Windows PowerShell :

    $env:APP_ENV = "dev"
    $env:RAPPORTS_CLE = "fictif"

La valeur fictive est réservée aux essais locaux.
Ne jamais enregistrer un véritable secret dans Git.

## Prérequis

- JDK 25
- Git
- Maven Wrapper fourni dans le dépôt
- Connexion Internet pour le premier téléchargement

Il n'est pas nécessaire d'installer Maven manuellement.

Vérifier la version de Java :

```bash
java -version
```

## Installation et exécution

Cloner le dépôt :

```bash
git clone https://github.com/brianklm/TaskFlow_Equipe10_new.git
cd TaskFlow_Equipe10_new
```

### macOS et Linux

```bash
./mvnw -version
./mvnw clean package
java -jar target/taskflow-1.2.0.jar
```

### Windows (PowerShell)

```powershell
.\mvnw.cmd -version
.\mvnw.cmd clean package
java -jar target/taskflow-1.2.0.jar
```

Exécuter les commandes depuis la racine du projet.

## JAR exécutable autonome

Maven Shade Plugin 3.6.1 permet de générer un JAR contenant le code de TaskFlow et les dépendances nécessaires à son exécution.

Après compilation, deux fichiers sont disponibles dans le dossier `target/` :

| Fichier                                  | Description                             |
| ---------------------------------------- | --------------------------------------- |
| `taskflow-1.2.0.jar`          | JAR autonome contenant les dépendances |
| `original-taskflow-1.2.0.jar` | JAR standard sans les dépendances      |

Le fichier destiné à la distribution est `taskflow-1.2.0.jar`.

Ce fichier peut être copié dans un autre répertoire et exécuté directement :

```bash
java -jar taskflow-1.2.0.jar
```

Java 25 doit être installé sur la machine. Aucune installation de Maven ni configuration manuelle du classpath n'est nécessaire pour exécuter le JAR autonome.

Les données, les journaux et les fichiers Excel sont générés relativement au répertoire de lancement de l'application.

## Menu principal

```text
TASKFLOW — Gestion des tâches

1. Ajouter une tâche
2. Afficher les tâches
3. Marquer une tâche comme terminée
4. Modifier la priorité d'une tâche
5. Gérer l'échéance d'une tâche
6. Sauvegarder les données
7. Exporter vers Excel
8. Envoyer le résumé des tâches
0. Quitter
```

L'utilisateur choisit une option en saisissant son numéro. L'option `0` permet de quitter le programme.

Utiliser l'option `6` pour sauvegarder les modifications avant de quitter.

## Modèle de tâche

Chaque tâche comprend :

| Champ      | Description                               |
| ---------- | ----------------------------------------- |
| ID         | Identifiant unique                        |
| Titre      | Nom ou description de la tâche           |
| Priorité  | BASSE, NORMALE ou ELEVEE                  |
| Échéance | Date facultative au format `AAAA-MM-JJ` |
| Statut     | À faire ou terminée                     |

La priorité par défaut est **Normale** et une nouvelle tâche est **à faire**.

## Structure du projet Maven

```text
TaskFlow_Equipe10_new/
├── .github/
├── .mvn/wrapper/
├── data/taches.txt
├── docs/
├── src/
│   └── main/
│       ├── java/taskflow/
│       └── resources/
├── verification/
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

| Classe                      | Rôle                                                     |
| --------------------------- | --------------------------------------------------------- |
| `Main.java`               | Démarrage de l'application                               |
| `ConsoleUI.java`          | Menu et saisies utilisateur                               |
| `Tache.java`              | Modèle d'une tâche                                      |
| `Priorite.java`           | Valeurs de priorité                                      |
| `Statut.java`             | États possibles d'une tâche                             |
| `GestionnaireTaches.java` | Ajout, consultation et modifications des tâches          |
| `GestionFichier.java`     | Lecture et écriture des données                         |
| `ExportExcel.java`        | Export des tâches au format Excel `.xlsx` (Apache POI) |

### Répertoires générés

| Répertoire  | Contenu                            |
| ------------ | ---------------------------------- |
| `target/`  | Classes compilées et fichiers JAR |
| `logs/`    | Journaux de l'application          |
| `exports/` | Fichiers Excel exportés           |

## Sauvegarde locale

Le code de `GestionFichier.java` utilise le chemin relatif **`data/taches.txt`** à partir du répertoire où l'application est lancée. Le dossier est créé si nécessaire lors de la sauvegarde.

Chaque ligne du fichier contient cinq champs séparés par des points-virgules :

```text
ID;Titre;Priorite;Echeance;Terminee
```

Exemple de **lignes de données** (sans en-tête) :

```text
1;Préparer le rapport Java;ELEVEE;2026-11-15;false
2;Réviser le cours;NORMALE;;false
3;Terminer le devoir;BASSE;2026-10-30;true
```

- Une échéance absente correspond à un champ vide.
- Le statut est représenté par `false` (à faire) ou `true` (terminée).
- Les données sont chargées au démarrage lorsque le fichier existe.
- La sauvegarde est déclenchée depuis le menu.
- Le format actuel n'est pas un CSV complet avec échappement : éviter les points-virgules dans les titres.

### Compatibilité avec la version v1.0.0

Le format de sauvegarde utilisé lors du mini-projet 1 est conservé.

Le dossier `Source/data/` a été déplacé vers `data/` lors de la migration Maven.

Pour récupérer les anciennes données, effectuer une copie de sauvegarde avant de placer le fichier dans `data/taches.txt`.

Les tests réalisés ont confirmé la compatibilité des anciennes données testées.

## Journalisation

TaskFlow utilise SLF4J comme interface de journalisation et Logback comme implémentation.

Les journaux sont enregistrés dans le fichier :

```text
logs/taskflow.log
```

Les événements INFO enregistrés comprennent notamment :

- Le démarrage de l'application.
- Le chargement des données.
- L'ajout réussi d'une tâche.
- La sauvegarde des données.
- La fermeture de l'application.

Les journaux de TaskFlow sont séparés de l'affichage du menu principal.

Les fichiers de journalisation générés ne doivent pas être versionnés.

Les journaux doivent éviter de contenir des renseignements personnels ou confidentiels.

## Export Excel

L'option **7. Exporter vers Excel** enregistre la liste des tâches dans un classeur Excel (`.xlsx`) produit avec Apache POI (`org.apache.poi:poi-ooxml` 5.5.1).

### Lancer TaskFlow avec ses dépendances

Depuis l'intégration de Maven Shade, le JAR autonome contient les bibliothèques nécessaires à l'export Excel.

Windows (PowerShell) :

```powershell
.\mvnw.cmd clean package
java -jar target/taskflow-1.2.0.jar
```

macOS et Linux :

```bash
./mvnw clean package
java -jar target/taskflow-1.2.0.jar
```

Aucune configuration manuelle du classpath n'est nécessaire.

### Nom et emplacement du fichier

Après le choix de l'option 7, l'application demande le nom du fichier :

- **Entrée sans rien saisir** : le fichier par défaut **`exports/taches.xlsx`** est utilisé, relatif au dossier où l'application est lancée. Le dossier `exports/` est créé automatiquement s'il n'existe pas.
- **Nom saisi** : l'extension `.xlsx` est ajoutée si elle manque (`rapport` devient `rapport.xlsx`). Un chemin peut être indiqué (`rapports/decembre`), mais le dossier doit déjà exister.
- Le chemin réellement utilisé est affiché : `Export réussi : exports/taches.xlsx (3 tâche(s))`.
- Un fichier existant portant le même nom est remplacé.

Le séparateur de chemin peut varier selon le système d'exploitation.

### Contenu du classeur

Le classeur contient une feuille nommée **« Tâches »**. La ligne 1 est l'en-tête, puis une ligne par tâche :

| ID | Titre                                     | Priorité | Échéance | Statut   |
| -- | ----------------------------------------- | --------- | ---------- | -------- |
| 1  | Préparer la présentation du sprint      | Élevée  | 2026-12-10 | À faire |
| 3  | Mettre à jour la documentation du projet | Normale   |            | À faire |

- Les valeurs sont identiques à celles de l'option 2 (Afficher les tâches).
- L'échéance est une vraie date Excel affichée au format `AAAA-MM-JJ` ; une tâche sans échéance laisse la cellule vide.
- Un exemple avec des données fictives est fourni : [`docs/demo/export_demo.xlsx`](docs/demo/export_demo.xlsx).

### Liste vide

Si aucune tâche n'existe, l'export réussit quand même : le classeur est créé avec **uniquement la ligne d'en-tête** et l'application affiche `Export réussi : exports/taches.xlsx (0 tâche(s))`.

### En cas d'échec

| Situation                                                    | Message affiché                                                                                                       |
| ------------------------------------------------------------ | ---------------------------------------------------------------------------------------------------------------------- |
| Le dossier saisi n'existe pas                                | `Erreur : le dossier de « … » est introuvable.`                                                                   |
| Le fichier est ouvert dans Excel et verrouillé              | `Erreur : impossible d'écrire le fichier « … ».` puis `S'il est ouvert dans Excel, fermez-le puis réessayez.` |
| Apache POI absent lors d'une exécution avec le JAR standard | `Erreur : la bibliothèque Apache POI est introuvable.`                                                              |

Pour ces erreurs prises en charge, aucune trace d'exception n'est affichée, aucun message de succès n'apparaît, les tâches ne sont pas modifiées et le menu principal s'affiche de nouveau.

Les fichiers exportés dans `exports/` ne sont pas versionnés (voir `.gitignore`). Utiliser des données fictives pour les démonstrations.

## Dépendances Maven

| Dépendance directe | Version | Rôle                                |
| ------------------- | ------- | ------------------------------------ |
| SLF4J API           | 2.0.20  | Interface de journalisation          |
| Logback Classic     | 1.6.8   | Implémentation de la journalisation |
| Apache POI OOXML    | 5.5.1   | Création des fichiers Excel         |

Maven récupère automatiquement les dépendances transitives nécessaires.

Pour afficher l'arbre des dépendances :

```bash
./mvnw org.apache.maven.plugins:maven-dependency-plugin:3.8.1:tree
```

Sous Windows :

```powershell
.\mvnw.cmd org.apache.maven.plugins:maven-dependency-plugin:3.8.1:tree
```

La configuration détaillée est disponible dans [docs/build.md](docs/build.md).

## Exemple d'utilisation

```text
Votre choix : 1
Titre : Préparer le rapport Java
Priorité : Élevée
Échéance : 2026-11-15

Votre choix : 2
```

Les libellés précis affichés peuvent varier selon la version du code et les fonctionnalités intégrées.

## Travail en équipe et Git

Le travail est organisé avec les **issues**, les **branches** et les **pull requests** du dépôt GitHub.

Processus recommandé :

1. Choisir une User Story et lire ses critères d'acceptation.
2. Actualiser la branche `main`.
3. Créer une branche dédiée, par exemple `feature/US-01`.
4. Modifier uniquement les parties nécessaires du code.
5. Compiler et tester la fonctionnalité.
6. Créer un commit explicite.
7. Envoyer la branche et ouvrir une pull request.
8. Faire relire, vérifier les tests, puis fusionner dans `main`.

Exemple :

```bash
git switch main
git pull --ff-only origin main
git switch -c feature/US-01
git add src/main/java/taskflow/Main.java src/main/java/taskflow/ConsoleUI.java
git commit -m "US-01 : afficher le menu et quitter proprement"
git push -u origin feature/US-01
```

## Vérifications recommandées

- Compilation sans erreur.
- Affichage du menu et sortie avec `0`.
- Gestion d'une saisie invalide.
- Ajout d'une tâche avec et sans priorité/échéance.
- Affichage d'une liste vide et d'une liste remplie.
- Modification du statut, de la priorité et de l'échéance.
- Sauvegarde et rechargement des données.
- Gestion d'un identifiant inexistant.
- Génération du fichier de journalisation.
- Exportation des tâches au format Excel.
- Exécution du JAR autonome dans un répertoire indépendant.

## Limites et évolutions possibles

La suppression d'une tâche, la modification de son titre, le tri, les filtres et une interface graphique ne font pas partie des onze User Stories initiales. Ces fonctionnalités pourraient être envisagées ultérieurement.

## Confidentialité

Utiliser des données fictives pour les démonstrations. Ne jamais publier de mots de passe, de secrets ou de renseignements personnels sensibles dans le dépôt.

## Tests de non-régression

### macOS et Linux

```bash
bash verification/rejouer.sh
```

### Windows PowerShell

```powershell
.\verification\rejouer.ps1
```

Les scripts compilent le projet avec Maven Wrapper, construisent le classpath nécessaire et comparent les sorties obtenues avec les références attendues.

| Répertoire                         | Description                                                         |
| ----------------------------------- | ------------------------------------------------------------------- |
| `verification/references/`        | Références historiques de la version v1.0.0                       |
| `verification/references-v1.1.0/` | Références actualisées après l'ajout de l'option d'export Excel |

Les références historiques sont conservées. Les nouvelles références tiennent compte de l'ajout volontaire de l'option 7 au menu principal.

## Intégration continue

GitHub Actions automatise les tests de non-régression.

| Système | Mode de vérification |
| -------- | --------------------- |
| Ubuntu   | GitHub Actions        |
| Windows  | GitHub Actions        |
| macOS    | Vérification locale  |

Les vérifications utilisent Java 25 et Maven Wrapper.

La configuration est disponible dans `.github/workflows/verification.yml`.

## Résultats des vérifications du 3 décembre 2026

| Vérification                                      | Résultat     |
| -------------------------------------------------- | ------------- |
| Compilation Maven                                  | BUILD SUCCESS |
| Tests de non-régression sur macOS                 | 9/9           |
| Génération du JAR autonome                       | Réussie      |
| Exécution du JAR dans un répertoire indépendant | Réussie      |
| Sauvegarde et rechargement des données            | Réussis      |
| Journalisation INFO                                | Réussie      |
| Export Excel depuis le JAR autonome                | Réussi       |

Ces résultats correspondent aux vérifications réalisées pendant l'intégration de D1.

Une nouvelle validation complète doit être effectuée avant la publication de la version finale.

## Versions du projet

| Version            | Description                                |
| ------------------ | ------------------------------------------ |
| `v1.0.0`         | Version de référence du mini-projet 1    |
| `1.1.0-SNAPSHOT` | Version de développement du mini-projet 2 |
| `v1.1.0`         | Version finale prévue pour la livraison   |

## Documentation complémentaire

- [Documentation Maven](docs/build.md)
- [Diagnostic du code](docs/diagnostic.md)
- [Rapport de refactoring](docs/rapport-refactoring-phase2.md)
- [Documentation des vérifications](verification/README.md)
- [Exemple d&#39;export Excel](docs/demo/export_demo.xlsx)

### Organisation et vérification

- [Organisation du mini-projet 2](docs/organisation.md)
- [Stratégie et résultats de vérification](docs/verification.md)


### Validation de la livraison

- Compilation Maven réussie.
- 10 tests JUnit réussis.
- 9 scénarios de non-régression réussis.
- Bridge Log4j vers SLF4J intégré.
- Six refactorings documentés.
- Licences et notices intégrées au JAR.

Consulter les rapports de compilation, de refactoring et de vérification dans docs/.

## Mini-projet 3 — Version 1.2.0

- Tests automatisés avec JUnit et JaCoCo.
- Configuration des environnements dev, test et prod.
- Gestion des secrets par variables d'environnement.
- Commande de résumé des tâches.
- Dockerisation et persistance des données.
- Intégration continue avec GitHub Actions.
- Publication des images Docker sur GHCR.
- Installation et retour arrière avec conservation des données.

### Documentation finale

[Rapport du mini-projet 3](docs/Documentation_TaskFlow.docx)

### Image Docker

    ghcr.io/brianklm/taskflow:1.2.0

### Exécution des tests

    ./mvnw -B clean verify

### Rapport de couverture JaCoCo

    target/site/jacoco/index.html

### Installation avec Docker Compose

Configurer le fichier .env en utilisant .env.example.
Renseigner localement le secret RAPPORTS_CLE.

    docker compose -f compose.ghcr.yaml pull
    docker compose -f compose.ghcr.yaml run --rm taskflow
