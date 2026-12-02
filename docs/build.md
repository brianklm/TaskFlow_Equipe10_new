# Documentation de compilation — TaskFlow

## 1. Environnement technique

- Java : JDK 25
- Maven : 3.10.2
- Maven Wrapper : 3.3.4
- Encodage : UTF-8
- Version du projet : 1.1.0-SNAPSHOT

## 2. Configuration du pom.xml

| Élément | Valeur |
|---|---|
| groupId | ca.inf1763.equipe10 |
| artifactId | taskflow |
| version | 1.1.0-SNAPSHOT |
| packaging | jar |
| Classe principale | taskflow.Main |

## 3. Plugins Maven

| Plugin | Version | Rôle |
|---|---|---|
| maven-clean-plugin | 3.5.0 | Nettoyage du dossier target |
| maven-resources-plugin | 3.5.0 | Gestion des ressources |
| maven-compiler-plugin | 3.14.1 | Compilation Java |
| maven-surefire-plugin | 3.6.1 | Exécution des tests unitaires |
| maven-jar-plugin | 3.4.2 | Génération du JAR |

Les versions sont fixées pour rendre la compilation reproductible.

## 4. Maven Wrapper

Maven Wrapper permet à tous les membres de compiler le projet
avec la même version de Maven sans installation manuelle.

### macOS et Linux

    ./mvnw -version
    ./mvnw clean package

### Windows PowerShell

    .\mvnw.cmd -version
    .\mvnw.cmd clean package

## 5. Exécution

Depuis la racine du projet :

    java -jar target/taskflow-1.1.0-SNAPSHOT.jar

## 6. Structure Maven

- src/main/java/taskflow/ : sources Java.
- target/classes/ : classes compilées.
- target/ : fichiers générés par Maven.
- data/taches.txt : données persistantes.
- verification/ : scénarios et références.
- .mvn/wrapper/ : configuration du Maven Wrapper.

## 7. Compatibilité des anciennes données

Le dossier Source/data/ a été déplacé vers data/.

Le format de sauvegarde reste inchangé :

    ID;Titre;Priorite;Echeance;Terminee

Une tâche créée avec la version v1.0.0 a été chargée
et sauvegardée avec la nouvelle version Maven.

La comparaison des fichiers avant et après sauvegarde
a confirmé que les données testées étaient identiques.

Pour récupérer un ancien fichier de données, effectuer
une sauvegarde avant de le copier dans data/taches.txt.

## 8. Tests de non-régression

### macOS et Linux

    bash verification/rejouer.sh

### Windows PowerShell

    .\verification\rejouer.ps1

Les scripts compilent le projet avec Maven Wrapper et
comparent les sorties aux références de la version v1.0.0.

## 9. Résultats du 2 décembre 2026

| Vérification | Résultat |
|---|---|
| Compilation Maven | BUILD SUCCESS |
| Compilation des classes Java | 7/7 |
| Génération du JAR | Réussie |
| Exécution du JAR | Réussie |
| Scénarios de non-régression sur macOS | 9/9 |
| Lecture des anciennes données testées | Réussie |
| Sauvegarde sans altération | Réussie |
| Validation Windows | En attente de la CI |
| Validation Linux | En attente de la CI |

## 10. Intégration continue

GitHub Actions exécute les scénarios sur macOS,
Windows et Linux avec Java 25.

## 11. Évolutions prévues

Les dépendances SLF4J, Logback et Apache POI seront
intégrées pendant la phase suivante du mini-projet.

La génération du JAR autonome avec ses dépendances
sera réalisée lors de la préparation du livrable final.
