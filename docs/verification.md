# Vérification --- TaskFlow (Équipe 10)

**Cours :** INF1763 --- Mini-projet 2 --- Automne 2026\
**Établissement :** Université du Québec en Outaouais\
**Dépôt :** https://github.com/brianklm/TaskFlow_Equipe10_new\
**Mise à jour :** 4 décembre 2026\
**Version testée :** 1.1.0-SNAPSHOT --- base intégrée `3080770`

## 1. Portée et méthode

La vérification vise à préserver les fonctionnalités du MP1, contrôler les refactorings, valider la construction Maven, la persistance, la journalisation, l'export Excel et la distribution autonome. Un résultat est déclaré réussi uniquement lorsqu'une exécution ou une preuve disponible le justifie. Les contrôles non exécutés restent identifiés comme tels.

## 2. Environnement

  Élément                          Configuration
  -------------------------------- -------------------------------
  Java                             JDK 25
  Construction                     Maven Wrapper
  Encodage                         UTF-8
  Journalisation                   SLF4J 2.0.20 et Logback 1.6.8
  Export                           Apache POI 5.5.1
  Tests                            JUnit 5.13.4
  Distribution                     Maven Shade 3.6.1
  Exécution locale du 4 décembre   macOS
  Validation Excel du 3 décembre   Windows 11, JDK 25.0.1

## 3. Références de non-régression

Le tag `v1.0.0` conserve la version MP1. Les sorties historiques sont conservées dans `verification/references/`. Les références adaptées au menu Excel sont dans `verification/references-v1.1.0/`. L'ajout intentionnel de l'option 7 est distingué d'une régression. Les scripts comparent les sorties obtenues aux références attendues.

### Exécution macOS et Linux

Depuis la racine du dépôt :

``` bash
java -version
bash verification/rejouer.sh
```

### Exécution Windows (PowerShell)

``` powershell
java -version
.\mvnw.cmd clean package
.\verification\rejouer.ps1
```

### Construction et lancement du JAR

``` bash
./mvnw clean package
java -jar target/taskflow-1.1.0.jar
```

Les commandes utilisent la version SNAPSHOT actuelle ; le nom du JAR devra être adapté après la publication de v1.1.0.

## 4. Résultats de non-régression

**Date :** 4 décembre 2026, 09 h 45 (heure locale). **Exécution :** Brian, macOS, branche DOC3 issue du commit `3080770`. Les changements DOC3 concernent uniquement la documentation.

  Référence                        Fonctionnalité             Résultat
  -------------------------------- -------------------------- ----------
  01_liste_vide.txt                Liste vide                 Réussi
  02_ajout_tache.txt               Ajout simple               Réussi
  03_ajout_priorite_echeance.txt   Priorité et échéance       Réussi
  04_saisies_invalides.txt         Validation des saisies     Réussi
  05_liste_plusieurs_taches.txt    Liste multiple             Réussi
  06_statut_tache.txt              Statut                     Réussi
  07_modifier_priorite.txt         Modification de priorité   Réussi
  08_gerer_echeance.txt            Gestion des échéances      Réussi
  09_sauvegarde_rechargement.txt   Persistance                Réussi

Bilan : 9 scénarios exécutés, 9 conformes aux références, aucun échec.

## 5. Couverture fonctionnelle historique

Les 17 contrôles du MP1 sont conservés comme grille de couverture. La correspondance ci-dessous est indicative : le succès d'un scénario automatisé ne prouve pas à lui seul chaque variante d'un critère d'acceptation.

  Test   US            Contrôle                                  Référence principale
  ------ ------------- ----------------------------------------- ---------------------------
  V01    US-01         Démarrage et menu                         01
  V02    US-01         Option inconnue et fermeture              04
  V03    US-02         Ajout avec valeurs par défaut             02
  V04    US-03         Priorité et date choisies                 03
  V05    US-04         Titre vide, correction ou annulation      04
  V06    US-04         Date invalide, correction ou annulation   04
  V07    US-05         Liste et total des tâches                 05
  V08    US-06         Liste vide                                01
  V09    US-07         Terminer une tâche                        06
  V10    US-08         Tâche déjà terminée                       06, détail à confirmer
  V11    US-08         Identifiant inexistant                    04/06, détail à confirmer
  V12    US-09         Modifier la priorité                      07
  V13    US-10         Attribuer et modifier une échéance        08
  V14    US-11         Retirer une échéance                      08
  V15    Persistance   Sauvegarder et recharger                  09
  V16    Persistance   Démarrage sans fichier                    01
  V17    Régression    Rejouer après intégration                 01 à 09

Les variantes de correction et d'annulation doivent être contrôlées selon les critères exacts des issues.

## 6. Construction Maven et tests JUnit

Résultat observé le 4 décembre à 09 h 45 :

``` text
Compiling 8 source files with javac [debug release 25]
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 9.624 s
9 scénario(s) exécuté(s).
Tous les scénarios correspondent aux références.
```

La compilation, les tests JUnit, la création du JAR et la construction du classpath ont réussi. Les tests JUnit concernent la validation Excel dans `src/test/java/taskflow/ExportExcelValidationTest.java`.

## 7. Validation de l'export Excel

Le rapport V2 de Karim Touré, daté du 3 décembre, documente les résultats suivants :

  Scénario   Contrôle                                       Verdict Windows
  ---------- ---------------------------------------------- -----------------
  S1         Une ou plusieurs tâches, colonnes et valeurs   Conforme
  S2         Liste vide, en-tête seul                       Conforme
  S3         Accents et caractères Unicode                  Conforme
  S4         Dates Excel numériques et cellules vides       Conforme
  S5         Statuts des tâches                             Conforme
  S6         Chemin invalide, retour au menu                Conforme
  S7         Nom personnalisé et extension XLSX             Conforme
  S8         Export depuis le JAR seul, quatre cas          Conforme

Bilan : 8/8 scénarios fonctionnels conformes sous Windows le 3 décembre. Les 10 tests JUnit ont également réussi sous macOS le 4 décembre. Cela ne constitue pas une nouvelle exécution du script S8 sous macOS.

Les classeurs relus le 4 décembre contiennent les colonnes ID, Titre, Priorité, Échéance et Statut. Les accents, les dates numériques (dont le 29 février 2028), les échéances absentes et les statuts ont été vérifiés par les tests.

Preuves : [rapport V2](RAPPORT_VALIDATION_ISSUE23.md), [preuves versionnées](preuves-issue23/), `target/preuves-issue23/` (résultats générés localement, non garantis dans un clone).

Pour reproduire les tests Excel :

``` bash
./mvnw test
```

Pour reproduire la validation du JAR sous Windows :

``` powershell
.\verification\valider-export-jar.ps1
```

Les contrôles visuels complémentaires dans Excel et le test d'un fichier verrouillé restent à confirmer conformément au rapport V2. Vérifier également les liens vers les captures avant la livraison.

## 8. Persistance et compatibilité

Les données sont enregistrées dans `data/taches.txt`, relativement au répertoire de lancement. Le format historique à cinq champs est conservé : `ID;Titre;Priorite;Echeance;Terminee`. Une échéance absente correspond à un champ vide. La sauvegarde est explicite.

Le scénario 09 confirme la sauvegarde et le rechargement le 4 décembre. Un essai antérieur de compatibilité avec les données MP1 a réussi ; il doit être répété depuis un clone propre sur le commit final.

Contrôler sur des copies : fichier absent, fichier mal formé, date invalide et titre contenant un point-virgule. Ne jamais écraser les données de l'équipe pour provoquer une erreur.

## 9. Journalisation

Les logs sont destinés au fichier `logs/taskflow.log`. Les niveaux INFO, WARN et ERROR sont présents dans le code. Le contrôle du 4 décembre relève notamment les événements d'ajout, de changement de statut, de priorité, d'échéance, de sauvegarde et les erreurs de saisie.

  -----------------------------------------------------------------------------------------------------
  Contrôle                                             Situation
  ---------------------------------------------------- ------------------------------------------------
  Présence des appels INFO/WARN/ERROR                  Confirmée par inspection du code

  Sortie console conforme aux références               9/9 le 4 décembre

  INFO après export réussi                             Corrigée, commit 5c45e52

  ERROR après export échoué                            Corrigée, commit 5c45e52

  Pont Log4j vers SLF4J                                Intégré, commit 9ab6432

  Absence de données personnelles dans tous les logs   Contrôle final à réaliser
  -----------------------------------------------------------------------------------------------------

Le message Log4j observé lors des premiers tests a été traité par le bridge log4j-to-slf4j. Il n'apparaît plus dans les derniers résultats locaux.

## 10. JAR autonome et dépendances

La construction Shade a réussi le 4 décembre. Le rapport V2 confirme un export fonctionnel dans quatre cas depuis un JAR copié seul hors du projet sous Windows. Un nouveau test autonome sur le commit final est nécessaire.

Les avertissements de ressources dupliquées concernent `META-INF/MANIFEST.MF`, `META-INF/LICENSE.txt` et `META-INF/LICENSE`. Ils n'ont pas bloqué la construction. La conservation des notices et licences applicables doit néanmoins être vérifiée avant distribution.

``` bash
./mvnw dependency:tree
```

## 11. Refactoring

Les refactorings doivent préserver le comportement observable. Les 9 scénarios réussis confirment l'absence de différence détectée par la suite de régression. Ils ne constituent pas une preuve de réalisation de chaque refactoring. Consulter [le rapport de refactoring](refactoring.md) ; R4 est documenté dans la PR #86.

## 12. Intégration continue et clone propre

  Environnement            Situation
  ------------------------ ---------------------------------------------------------
  macOS                    10/10 JUnit et 9/9 régression le 4 décembre
  Windows                  8/8 Excel et 10/10 JUnit selon le rapport du 3 décembre
  GitHub Actions Ubuntu    Résultat final à confirmer
  GitHub Actions Windows   Résultat final à confirmer
  Clone propre V3          Validation finale attendue

Procédure proposée pour V3 :

``` bash
TEST_DIR=$(mktemp -d)
git clone https://github.com/brianklm/TaskFlow_Equipe10_new.git "$TEST_DIR/TaskFlow"
cd "$TEST_DIR/TaskFlow"
java -version
git rev-parse HEAD
bash verification/rejouer.sh
```

Copier ensuite le JAR dans un autre dossier temporaire, le lancer seul, ajouter une tâche, sauvegarder, relancer, exporter vers Excel et inspecter les logs. Noter le commit, le système, la date, le testeur et les résultats. Après publication, répéter sur le tag v1.1.0.

## 13. Journal des anomalies et points ouverts

  -----------------------------------------------------------------------------------------------------------------
  ID                      Description                                     État
  ----------------------- ----------------------------------------------- -----------------------------------------
  A1                      INFO absent après export réussi                 Correction testée le 4 décembre 2026

  A2                      ERROR absent après export échoué                Correction testée le 4 décembre 2026

  C2                      Fournisseur Log4j absent                        Confirmé le 4 décembre

  A3                      Ressources de licences dupliquées dans Shade    Conformité à examiner

  A4                      Affichage de certains caractères sous Windows   Observation V2, classeurs conformes

  A5                      Captures et fichier Excel verrouillé            Vérifications complémentaires attendues

  R4                      Preuve de séparation des responsabilités        À confirmer
  -----------------------------------------------------------------------------------------------------------------

Les anciens risques MP1 liés aux chemins des sources et aux fichiers Java vides ne sont pas repris comme anomalies confirmées : la compilation Maven actuelle réussit. La compatibilité des données reste un contrôle distinct.

## 14. Fiche de suivi

  ----------------------------------------------------------------------------------------------------------------
  Date           Testeur            Contrôle                   Résultat                    Preuve
  -------------- ------------------ -------------------------- --------------------------- -----------------------
  03-12-2026     Karim Touré        Excel V2                   8/8, 10 JUnit réussis       Rapport V2

  04-12-2026     Brian              Maven, JUnit, régression   BUILD SUCCESS, 10/10, 9/9   Terminal 09 h 45

  À compléter    Emmanuel / Odile   V3 clone propre            En attente                  Journal à produire

  À compléter    Équipe             Version finale v1.1.0      En attente                  CI et preuves finales
  ----------------------------------------------------------------------------------------------------------------

## 15. Validation finale

-   [x] Compilation Maven réussie sur la version de développement testée.
-   [x] 9 scénarios de non-régression conformes.
-   [x] 10 tests JUnit réussis.
-   [x] 8 scénarios Excel conformes selon le rapport V2.
-   [x] Construction du JAR autonome réussie.
-   [ ] Corriger et retester les anomalies de journalisation.
-   [ ] Vérifier les licences et les contrôles Excel complémentaires.
-   [ ] Confirmer R4, la couverture des critères et les résultats CI.
-   [ ] Valider le clone propre et la compatibilité des données historiques.
-   [ ] Relire les documents et valider le JAR de la version finale.

## 16. Conclusion

Les résultats disponibles établissent une base fonctionnelle stable : 9/9 scénarios de non-régression, 10/10 tests JUnit et 8/8 scénarios Excel selon les périmètres et dates indiqués. La construction Maven réussit. La version finale ne doit cependant être déclarée entièrement validée qu'après traitement des points ouverts et vérification du commit de livraison.


## Validation complémentaire de la livraison

Date : 4 décembre 2026.
Environnement : macOS, Java 25, Maven Wrapper.

| Contrôle | Résultat |
|---|---|
| Compilation Maven après R4 | BUILD SUCCESS |
| Tests JUnit | 10/10 |
| Scénarios de non-régression | 9/9 |
| Export Excel autonome avant R4 | Réussi |
| Journalisation INFO, WARN et ERROR | Vérifiée sur les cas testés |
| Confidentialité des erreurs de chargement avant R4 | Vérifiée |
| Correction A1 | Réussie |
| Correction A2 | Réussie |
| Bridge Log4j | Intégré |
| R4 | PR #86 fusionnée dans release/v1.1.0 |
| Licences et notices | 32 fichiers intégrés |

Les résultats CI finaux, le clone neuf et les contrôles manuels complémentaires restent à confirmer.

## Validation V3 — Clone neuf de la version 1.1.0

Date : 4 décembre 2026.
Commit testé : 32986a5.
Environnement : macOS, Java 25 et Maven Wrapper.

- Clonage depuis GitHub : réussi.
- Compilation Maven : BUILD SUCCESS.
- Tests JUnit : 10/10.
- Non-régression : 9/9.
- Exécution du JAR autonome : réussie.
- Ajout et sauvegarde d'une tâche : réussis.
- Export Excel : réussi.
- Journalisation INFO : vérifiée.
- Fichier de données corrompu : correctement détecté.
- Préservation du fichier original : vérifiée avec cmp.
- Absence du marqueur confidentiel dans les logs : vérifiée.

La validation locale sur un clone neuf est réussie.
