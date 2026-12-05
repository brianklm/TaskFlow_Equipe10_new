# Documentation de compilation — TaskFlow

## 1. Environnement technique

- Java : JDK 25
- Maven : 3.10.2
- Maven Wrapper : 3.3.4
- Encodage : UTF-8
- Version du projet : 1.1.0

## 2. Configuration du pom.xml

| Élément         | Valeur              |
| ----------------- | ------------------- |
| groupId           | ca.inf1763.equipe10 |
| artifactId        | taskflow            |
| version           | 1.1.0-SNAPSHOT      |
| packaging         | jar                 |
| Classe principale | taskflow.Main       |

### Propriétés de compilation

```xml
<properties>
    <maven.compiler.release>25</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
</properties>
```

Ces propriétés définissent la version Java ciblée et l'encodage utilisé pour la compilation du projet.

## 3. Plugins Maven

| Plugin                 | Version | Rôle                          |
| ---------------------- | ------- | ------------------------------ |
| maven-clean-plugin     | 3.5.0   | Nettoyage du dossier target    |
| maven-resources-plugin | 3.5.0   | Gestion des ressources         |
| maven-compiler-plugin  | 3.14.1  | Compilation Java               |
| maven-surefire-plugin  | 3.6.1   | Exécution des tests unitaires |
| maven-jar-plugin       | 3.4.2   | Génération du JAR standard   |
| maven-shade-plugin     | 3.6.1   | Génération du JAR autonome   |

Les versions déclarées dans le POM sont fixées pour favoriser la reproductibilité de la compilation.

Le plugin maven-dependency-plugin 3.8.1 est également utilisé explicitement dans les scripts de vérification pour construire le classpath d'exécution.

## 4. Maven Wrapper

Maven Wrapper permet à tous les membres de compiler le projet avec la même version de Maven sans installation manuelle.

Une connexion Internet est nécessaire lors du premier téléchargement de Maven et des dépendances.

### macOS et Linux

```bash
java -version
./mvnw -version
./mvnw clean package
```

### Windows PowerShell

```powershell
java -version
.\mvnw.cmd -version
.\mvnw.cmd clean package
```

## 5. Dépendances directes

Une dépendance directe est une bibliothèque déclarée explicitement dans le fichier pom.xml.

| GroupId        | ArtifactId      | Version | Rôle                                |
| -------------- | --------------- | ------- | ------------------------------------ |
| org.slf4j      | slf4j-api       | 2.0.20  | Interface de journalisation          |
| ch.qos.logback | logback-classic | 1.6.8   | Implémentation de la journalisation |
| org.apache.poi | poi-ooxml       | 5.5.1   | Exportation Excel                    |

### SLF4J

SLF4J fournit une interface de journalisation indépendante de son implémentation.

### Logback

Logback constitue l'implémentation de journalisation utilisée par TaskFlow.

Les événements sont enregistrés dans logs/taskflow.log.

### Apache POI

Apache POI permet de créer des classeurs Excel au format .xlsx.

La fonctionnalité d'exportation est regroupée dans la classe ExportExcel.java.

## 6. Dépendances transitives

Une dépendance transitive est une bibliothèque nécessaire au fonctionnement d'une dépendance directe.

Maven récupère automatiquement ces bibliothèques.

| Bibliothèque        | Version | Rôle                                         |
| -------------------- | ------- | --------------------------------------------- |
| logback-core         | 1.6.8   | Moteur interne de Logback                     |
| poi                  | 5.5.1   | Fonctionnalités principales Apache POI       |
| poi-ooxml-lite       | 5.5.1   | Schémas OOXML                                |
| xmlbeans             | 5.3.0   | Traitement XML                                |
| commons-codec        | 1.20.0  | Encodage et décodage                         |
| commons-math3        | 3.6.1   | Calculs mathématiques                        |
| SparseBitSet         | 1.3     | Gestion des ensembles de bits                 |
| commons-compress     | 1.28.0  | Compression des documents                     |
| commons-lang3        | 3.18.0  | Utilitaires Java                              |
| commons-io           | 2.21.0  | Gestion des entrées et sorties               |
| curvesapi            | 1.08    | Calcul de courbes                             |
| log4j-api            | 2.24.3  | Interface de journalisation utilisée par POI |
| commons-collections4 | 4.5.0   | Structures de données                        |

L'analyse du 3 décembre 2026 identifie trois dépendances directes et treize dépendances transitives, avant l'intégration du bridge C2.

## 7. Arbre des dépendances

### macOS et Linux

```bash
./mvnw org.apache.maven.plugins:maven-dependency-plugin:3.8.1:tree
```

### Windows PowerShell

```powershell
.\mvnw.cmd org.apache.maven.plugins:maven-dependency-plugin:3.8.1:tree
```

### Arbre observé le 3 décembre 2026

```text
ca.inf1763.equipe10:taskflow:jar:1.1.0-SNAPSHOT
├── org.slf4j:slf4j-api:2.0.20
├── ch.qos.logback:logback-classic:1.6.8
│   └── ch.qos.logback:logback-core:1.6.8
└── org.apache.poi:poi-ooxml:5.5.1
    ├── org.apache.poi:poi:5.5.1
    │   ├── commons-codec:commons-codec:1.20.0
    │   ├── org.apache.commons:commons-math3:3.6.1
    │   └── com.zaxxer:SparseBitSet:1.3
    ├── org.apache.poi:poi-ooxml-lite:5.5.1
    ├── org.apache.xmlbeans:xmlbeans:5.3.0
    ├── org.apache.commons:commons-compress:1.28.0
    │   └── org.apache.commons:commons-lang3:3.18.0
    ├── commons-io:commons-io:2.21.0
    ├── com.github.virtuald:curvesapi:1.08
    ├── org.apache.logging.log4j:log4j-api:2.24.3
    └── org.apache.commons:commons-collections4:4.5.0
```

Cette analyse permet de comprendre l'origine des bibliothèques et d'identifier les conflits éventuels.

## 8. Journalisation

### Architecture actuelle

```text
TaskFlow
    |
    v
SLF4J API
    |
    v
Logback Classic
    |
    v
logs/taskflow.log
```

Les événements INFO comprennent notamment :

- Le démarrage de l'application.
- Le chargement des données.
- L'ajout réussi d'une tâche.
- La sauvegarde des données.
- La fermeture de l'application.

Les journaux de TaskFlow sont séparés de l'interface console.

Les journaux doivent éviter de contenir des renseignements personnels ou confidentiels.

### Journalisation d'Apache POI

Apache POI introduit transitivement log4j-api 2.24.3.

Lors des tests d'exportation Excel, le message suivant a été observé :

```text
ERROR Log4j API could not find a logging provider.
```

L'exportation Excel fonctionne malgré ce message.

### Bridge Log4j vers SLF4J

La tâche C2 a permis l'intégration de log4j-to-slf4j pour rediriger les événements Log4j vers SLF4J et Logback.

L'architecture attendue est :

```text
TaskFlow                  Apache POI
    |                          |
    |                      Log4j API
    |                          |
    |                    log4j-to-slf4j
    |                          |
    +----------> SLF4J <-------+
                   |
                   v
                Logback
                   |
                   v
           logs/taskflow.log
```

La version du bridge doit être compatible avec log4j-api.

Logback doit rester l'unique fournisseur SLF4J.

Le bridge inverse log4j-slf4j2-impl ne doit pas être ajouté simultanément, afin d'éviter une boucle de redirection.

C2 a été intégré dans le commit 9ab6432 avec log4j-to-slf4j 2.24.3.

## 9. Génération du JAR autonome

Maven Shade Plugin 3.6.1 permet de regrouper les classes du projet et les dépendances nécessaires dans un seul fichier JAR exécutable.

Cette fonctionnalité a été intégrée dans main avec la Pull Request #76.

### Configuration

Le plugin est exécuté pendant la phase Maven package.

La configuration comprend :

- La déclaration de taskflow.Main comme classe principale.
- La fusion des ressources de services Java.
- La fusion des fichiers NOTICE Apache.
- L'exclusion des signatures invalidées par l'assemblage.
- L'exclusion des descripteurs de modules incompatibles.
- La déclaration de l'attribut Multi-Release.
- La désactivation de createDependencyReducedPom.

### Compilation

macOS et Linux :

```bash
./mvnw clean package
```

Windows PowerShell :

```powershell
.\mvnw.cmd clean package
```

### Artefacts générés

| Fichier                              | Description  | Taille approximative |
| ------------------------------------ | ------------ | -------------------- |
| taskflow-1.1.0.jar          | JAR autonome | 20 Mo                |
| original-taskflow-1.1.0.jar | JAR standard | 21 Ko                |

Les deux fichiers sont générés dans target/.

Le JAR autonome est destiné à la distribution.

### Avertissements Maven Shade

Des ressources portant le même nom existent dans plusieurs dépendances :

- META-INF/MANIFEST.MF
- META-INF/LICENSE.txt
- META-INF/LICENSE

Ces avertissements n'empêchent pas la compilation.

Les licences et notices des bibliothèques doivent cependant être vérifiées avant la distribution finale.

## 10. Exécution

Depuis la racine du projet :

```bash
java -jar target/taskflow-1.1.0.jar
```

Le JAR autonome contient les dépendances nécessaires.

Il ne nécessite ni installation de Maven ni configuration manuelle du classpath pour son exécution.

Java 25 doit être disponible sur la machine.

## 11. Structure Maven

| Répertoire             | Rôle                          |
| ----------------------- | ------------------------------ |
| src/main/java/taskflow/ | Sources Java                   |
| src/main/resources/     | Ressources de configuration    |
| target/classes/         | Classes compilées             |
| target/                 | Artefacts générés par Maven |
| data/taches.txt         | Données persistantes          |
| logs/                   | Journaux d'exécution          |
| exports/                | Fichiers Excel générés      |
| verification/           | Scénarios et références     |
| .mvn/wrapper/           | Configuration du Maven Wrapper |

Les fichiers générés sont exclus du versionnement selon les règles définies dans .gitignore.

## 12. Compatibilité des anciennes données

Le dossier Source/data/ a été déplacé vers data/.

Le format de sauvegarde reste inchangé :

```text
ID;Titre;Priorite;Echeance;Terminee
```

Une tâche créée avec la version v1.0.0 a été chargée et sauvegardée avec la nouvelle version Maven.

La comparaison des fichiers avant et après sauvegarde a confirmé que les données testées étaient identiques.

Pour récupérer un ancien fichier de données, effectuer une sauvegarde avant de le copier dans data/taches.txt.

## 13. Tests de non-régression

### macOS et Linux

```bash
bash verification/rejouer.sh
```

### Windows PowerShell

```powershell
.\verification\rejouer.ps1
```

Les scripts compilent le projet avec Maven Wrapper, construisent le classpath nécessaire et comparent les sorties obtenues aux références attendues.

### Références

| Répertoire                     | Description                                                |
| ------------------------------- | ---------------------------------------------------------- |
| verification/references/        | Références historiques de v1.0.0                         |
| verification/references-v1.1.0/ | Références actualisées après l'ajout de l'export Excel |

Les références historiques sont conservées.

Les nouvelles références prennent en compte l'ajout volontaire de l'option 7 au menu principal.

Les tests exécutent les classes avec leur classpath Maven. Un test indépendant du JAR autonome reste donc nécessaire.

## 14. Vérification du JAR autonome

Le JAR autonome doit fonctionner dans un répertoire indépendant du dépôt Git.

### macOS et Linux

```bash
./mvnw clean package

TEST_JAR="$(mktemp -d)"

cp target/taskflow-1.1.0.jar "$TEST_JAR/"

(
    cd "$TEST_JAR"
    java -jar taskflow-1.1.0.jar
)
```

### Windows PowerShell

```powershell
.\mvnw.cmd clean package

$TestJar = Join-Path $env:TEMP ("taskflow-" + [guid]::NewGuid())

New-Item -ItemType Directory -Path $TestJar

Copy-Item target/taskflow-1.1.0.jar $TestJar

Push-Location $TestJar

java -jar taskflow-1.1.0.jar

Pop-Location
```

### Vérifications à effectuer

- Démarrer l'application.
- Ajouter une tâche fictive.
- Afficher les tâches.
- Sauvegarder avec l'option 6.
- Exporter vers Excel avec l'option 7.
- Quitter avec l'option 0.
- Relancer l'application.
- Vérifier le rechargement des données.
- Vérifier le fichier de journalisation.
- Ouvrir le fichier Excel généré.

Les fichiers attendus après sauvegarde et exportation sont :

```text
data/taches.txt
logs/taskflow.log
exports/taches.xlsx
```

## 15. Résultats des vérifications

Les vérifications locales réalisées sur macOS les 2 et 3 décembre 2026 ont donné les résultats suivants :

| Vérification                                      | Résultat     |
| -------------------------------------------------- | ------------- |
| Compilation Maven                                  | BUILD SUCCESS |
| Compilation des sources Java                       | 8 fichiers    |
| Génération du JAR standard                       | Réussie      |
| Génération du JAR autonome                       | Réussie      |
| Lecture des anciennes données testées            | Réussie      |
| Sauvegarde sans altération des données testées  | Réussie      |
| Exécution du JAR dans un répertoire indépendant | Réussie      |
| Journalisation INFO                                | Réussie      |
| Export Excel depuis le JAR autonome                | Réussi       |

### Tests du 3 décembre 2026 à 22 h 30

| Scénario                      | Résultat |
| ------------------------------ | --------- |
| 01_liste_vide.txt              | Réussi   |
| 02_ajout_tache.txt             | Réussi   |
| 03_ajout_priorite_echeance.txt | Réussi   |
| 04_saisies_invalides.txt       | Réussi   |
| 05_liste_plusieurs_taches.txt  | Réussi   |
| 06_statut_tache.txt            | Réussi   |
| 07_modifier_priorite.txt       | Réussi   |
| 08_gerer_echeance.txt          | Réussi   |
| 09_sauvegarde_rechargement.txt | Réussi   |

**Résultat global : 9 scénarios réussis sur 9.**

Tous les scénarios correspondent aux références.

Durée de la compilation Maven : 4,503 secondes.

Une nouvelle validation complète devra être effectuée après les dernières intégrations et avant la livraison.

## 16. Intégration continue

GitHub Actions automatise les tests de non-régression.

Le fichier de configuration est :

```text
.github/workflows/verification.yml
```

| Système | Mode de vérification           |
| -------- | ------------------------------- |
| Ubuntu   | Automatique avec GitHub Actions |
| Windows  | Automatique avec GitHub Actions |
| macOS    | Vérification locale            |

Les vérifications utilisent Java 25 et Maven Wrapper.

Les résultats automatiques sont consultables dans l'onglet Actions du dépôt GitHub.

## 17. Versionnement et distribution

| Version        | Description                                |
| -------------- | ------------------------------------------ |
| v1.0.0         | Version de référence du mini-projet 1    |
| 1.1.0-SNAPSHOT | Version de développement du mini-projet 2 |
| v1.1.0         | Version finale prévue pour la livraison   |

Avant la publication de la version finale :

1. Intégrer les dernières fonctionnalités.
2. Valider les dépendances et la journalisation.
3. Vérifier les licences et notices.
4. Exécuter les tests de non-régression.
5. Vérifier le JAR autonome.
6. Actualiser la version du projet dans le POM.
7. Créer le tag Git v1.1.0.
8. Publier le JAR autonome dans une GitHub Release.

La version v1.0.0 doit être conservée pour assurer la traçabilité du mini-projet 1.

## 18. Conclusion

La migration vers Maven standardise la compilation et facilite la gestion des dépendances de TaskFlow.

SLF4J et Logback permettent la journalisation. Apache POI permet l'exportation des tâches vers Excel. Maven Shade permet de générer un JAR autonome.

Les tests de non-régression permettent de vérifier la conservation des fonctionnalités existantes et de préparer la livraison finale du mini-projet 2.


## Actualisation finale — 4 décembre 2026

- Bridge log4j-to-slf4j 2.24.3 intégré.
- Redirection des événements Log4j vers SLF4J et Logback.
- Aucun avertissement de fournisseur Log4j observé lors des derniers tests.
- 32 fichiers de licences et notices intégrés dans META-INF/third-party-licenses/.
- Les avertissements de ressources dupliquées de Maven Shade subsistent.
- La conformité juridique complète des licences reste à examiner.
- Compilation Maven réussie.
- Tests JUnit : 10/10.
- Non-régression : 9/9.
