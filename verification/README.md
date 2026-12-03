# Scénarios rejouables — TaskFlow v1.0.0

Les fichiers de `scenarios/` contiennent les saisies envoyées à l'application. Les fichiers qui portent le même nom dans `references/` contiennent la sortie attendue produite avec le code du tag v1.0.0.

Depuis la racine du dépôt, exécuter :

```bash
bash verification/rejouer.sh
```

Le script compile le projet avec Maven Wrapper, exécute chaque scénario dans un dossier de données temporaire isolé, puis compare la sortie à sa référence avec `diff`. Il ne modifie jamais les références. Il faut disposer du JDK 25 et de Bash ou PowerShell.

Le scénario `09_sauvegarde_rechargement.txt` contient une ligne spéciale `### RESTART ###` : elle demande au script de fermer puis relancer l'application en conservant le même dossier de données. Cela permet de vérifier que la sauvegarde est bien rechargée.

Les dates utilisées sont fixes afin que les sorties restent reproductibles.

## Compatibilité multiplateforme

Les scripts de vérification utilisent UTF-8 pour la compilation
et l'exécution de Java.

### macOS et Linux

```bash
bash verification/rejouer.sh
```

### Windows (PowerShell)

```powershell
.\verification\rejouer.ps1
```

### Vérification automatique

GitHub Actions exécute les scénarios de non-régression
sur macOS, Windows et Linux avec Java 25 (Temurin).

Les différences de fins de ligne CRLF/LF sont prises en compte
lors de la comparaison des sorties.

Les fichiers de référence restent inchangés.

## Migration Maven

- Maven : 3.10.2
- Java : 25
- Sources : src/main/java/taskflow/
- Classes compilees : target/classes/
- References : version v1.0.0

La compilation est effectuee automatiquement par Maven Wrapper.

## Validation du 2 decembre 2026

- macOS : compilation reussie.
- Tests de non-regression : 9/9 reussis.
- Fichiers de reference : inchanges.
- Lecture des anciennes donnees : reussie.
- Sauvegarde sans alteration : reussie.
- Windows et Linux : validation CI en attente.

## Références de la version 1.1.0

Les références historiques de la version 1.0.0 sont conservées
dans verification/references/.

Les références adaptées à la version 1.1.0 sont disponibles
dans verification/references-v1.1.0/.

La seule différence introduite dans les neuf références est
l'ajout de l'option « 7. Exporter vers Excel » dans le menu.

Les scripts Bash et PowerShell utilisent désormais ces nouvelles
références pour vérifier les anciennes fonctionnalités.
