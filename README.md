# TaskFlow — Flux de tâches

Application Java en console pour gérer une liste de tâches (priorité, échéance et statut), avec sauvegarde locale.

**Cours :** INF1763 — Mini-projet 2 — Automne 2026
**Équipe :** n° 10 — Université du Québec en Outaouais

## Équipe

| Membre | Responsabilité de coordination |
|---|---|
| Kelome Mamondé Brian | Dépôt et intégrations |
| Trabant Christ Emmanuel | Vérifications |
| Kolié Odile Haoussa | Documentation |
| Touré Karim | Backlog et projets GitHub |
| Agoua Sopie Doryne Marie-Noëlle | Suivi des itérations et rétrospectives |

**Dépôt :** https://github.com/brianklm/TaskFlow_Equipe10_new

## Fonctionnalités prévues (User Stories)

| US | Description |
|---|---|
| US-01 | Afficher le menu et quitter proprement |
| US-02 | Ajouter une tâche avec valeurs par défaut |
| US-03 | Ajouter une tâche avec priorité et échéance |
| US-04 | Refuser un ajout invalide et permettre de corriger ou d'annuler |
| US-05 | Afficher la liste des tâches |
| US-06 | Afficher un message pour une liste vide |
| US-07 | Marquer une tâche comme terminée |
| US-08 | Signaler une tâche déjà terminée ou un identifiant inconnu |
| US-09 | Modifier la priorité d'une tâche |
| US-10 | Attribuer ou modifier l'échéance d'une tâche |
| US-11 | Retirer l'échéance d'une tâche |

Le statut de chaque US est suivi dans les issues GitHub. Une fonctionnalité n'est considérée comme terminée qu'après vérification de ses critères d'acceptation.

## Prérequis

- JDK 25
- Git
- Maven Wrapper fourni dans le dépôt
- Connexion Internet pour le premier téléchargement

## Installation et exécution

Cloner le dépôt :

```bash
git clone https://github.com/brianklm/TaskFlow_Equipe10_new.git
cd TaskFlow_Equipe10_new
```

### macOS et Linux

```bash
./mvnw clean package
java -jar target/taskflow-1.1.0-SNAPSHOT.jar
```

### Windows (PowerShell)

```powershell
.\mvnw.cmd clean package
java -jar target/taskflow-1.1.0-SNAPSHOT.jar
```

Exécuter les commandes depuis la racine du projet.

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
0. Quitter
```

L'utilisateur choisit une option en saisissant son numéro. L'option `0` permet de quitter le programme.

## Modèle de tâche

Chaque tâche comprend :

| Champ | Description |
|---|---|
| ID | Identifiant unique |
| Titre | Nom ou description de la tâche |
| Priorité | BASSE, NORMALE ou ELEVEE |
| Échéance | Date facultative au format `AAAA-MM-JJ` |
| Statut | À faire ou terminée |

La priorité par défaut est **Normale** et une nouvelle tâche est **à faire**.

## Structure du projet Maven

```text
TaskFlow_Equipe10_new/
├── .github/
├── .mvn/wrapper/
├── data/taches.txt
├── docs/
├── src/main/java/taskflow/
├── verification/
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

| Classe | Rôle |
|---|---|
| `Main.java` | Démarrage de l'application |
| `ConsoleUI.java` | Menu et saisies utilisateur |
| `Tache.java` | Modèle d'une tâche |
| `Priorite.java` | Valeurs de priorité |
| `Statut.java` | États possibles d'une tâche |
| `GestionnaireTaches.java` | Ajout, consultation et modifications des tâches |
| `GestionFichier.java` | Lecture et écriture des données |
| `ExportExcel.java` | Export des tâches au format Excel `.xlsx` (Apache POI) |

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

## Export Excel

L'option **7. Exporter vers Excel** enregistre la liste des tâches dans un classeur Excel (`.xlsx`) produit avec Apache POI (`org.apache.poi:poi-ooxml` 5.5.1).

### Lancer TaskFlow avec ses dépendances

Le JAR simple (`java -jar target/taskflow-1.1.0-SNAPSHOT.jar`) ne contient pas Apache POI : l'export y affiche « la bibliothèque Apache POI est introuvable ». Pour utiliser l'export, lancer l'application avec le classpath Maven complet, depuis la racine du projet.

Windows (PowerShell) :

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd -q dependency:build-classpath "-Dmdep.outputFile=target/classpath.txt"
java -cp "target/classes;$(Get-Content target/classpath.txt)" taskflow.Main
```

macOS et Linux :

```bash
./mvnw clean package
./mvnw -q dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
java -cp "target/classes:$(cat target/classpath.txt)" taskflow.Main
```

Un JAR autonome incluant les dépendances est prévu pour la phase 5.

### Nom et emplacement du fichier

Après le choix de l'option 7, l'application demande le nom du fichier :

- **Entrée sans rien saisir** : le fichier par défaut **`exports/taches.xlsx`** est utilisé, relatif au dossier où l'application est lancée. Le dossier `exports/` est créé automatiquement s'il n'existe pas.
- **Nom saisi** : l'extension `.xlsx` est ajoutée si elle manque (`rapport` devient `rapport.xlsx`). Un chemin peut être indiqué (`rapports/decembre`), mais le dossier doit déjà exister.
- Le chemin réellement utilisé est affiché : `Export réussi : exports\taches.xlsx (3 tâche(s))`.
- Un fichier existant portant le même nom est remplacé.

### Contenu du classeur

Le classeur contient une feuille nommée **« Tâches »**. La ligne 1 est l'en-tête, puis une ligne par tâche :

| ID | Titre | Priorité | Échéance | Statut |
|---|---|---|---|---|
| 1 | Préparer la présentation du sprint | Élevée | 2026-12-10 | À faire |
| 3 | Mettre à jour la documentation du projet | Normale | | À faire |

- Les valeurs sont identiques à celles de l'option 2 (Afficher les tâches).
- L'échéance est une vraie date Excel affichée au format `AAAA-MM-JJ` ; une tâche sans échéance laisse la cellule vide.
- Un exemple avec des données fictives est fourni : [`docs/demo/export_demo.xlsx`](docs/demo/export_demo.xlsx).

### Liste vide

Si aucune tâche n'existe, l'export réussit quand même : le classeur est créé avec **uniquement la ligne d'en-tête** et l'application affiche `Export réussi : exports\taches.xlsx (0 tâche(s))`.

### En cas d'échec

| Situation | Message affiché |
|---|---|
| Le dossier saisi n'existe pas | `Erreur : le dossier de « … » est introuvable.` |
| Le fichier est ouvert dans Excel (Windows) | `Erreur : impossible d'écrire le fichier « … ».` puis `S'il est ouvert dans Excel, fermez-le puis réessayez.` |
| Apache POI absent (JAR simple) | `Erreur : la bibliothèque Apache POI est introuvable.` |

Aucune trace d'exception n'est affichée, aucun message de succès n'apparaît, les tâches ne sont pas modifiées et le menu principal s'affiche de nouveau.

Les fichiers exportés dans `exports/` ne sont pas versionnés (voir `.gitignore`). Utiliser des données fictives pour les démonstrations.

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
2. Créer une branche dédiée, par exemple `feature/US-01`.
3. Modifier uniquement les parties nécessaires du code.
4. Compiler et tester la fonctionnalité.
5. Créer un commit explicite.
6. Envoyer la branche et ouvrir une pull request.
7. Faire relire, puis fusionner dans `main`.

Exemple :

```bash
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

## Limites et évolutions possibles

La suppression d'une tâche, la modification de son titre, le tri, les filtres et une interface graphique ne font pas partie des onze User Stories indiquées. Ces fonctionnalités pourraient être envisagées ultérieurement.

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

Voir [la documentation Maven](docs/build.md).
