# Organisation du travail --- TaskFlow (Équipe 10)

**Cours :** INF1763 --- Mini-projet 2 --- Automne 2026\
**Établissement :** Université du Québec en Outaouais\
**Dépôt :** https://github.com/brianklm/TaskFlow_Equipe10_new\
**Mise à jour :** 4 décembre 2026\
**Version de référence :** v1.0.0 --- **Version cible :** v1.1.0

## 1. Objectifs

Le mini-projet 2 poursuit le développement de TaskFlow, application Java de gestion de tâches en console. Il vise à améliorer la maintenabilité du code, préserver les fonctionnalités du MP1, standardiser la construction avec Maven, introduire la journalisation et l'export Excel, puis distribuer un JAR autonome.

## 2. Équipe et responsabilités

  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  Membre                            Coordination                             Travaux MP2
  --------------------------------- ---------------------------------------- ---------------------------------------------------------------------------------------------
  Kelome Mamondé Brian              Dépôt, intégrations et coordination      Références initiales, R5, migration Maven, intégration, JAR, documentation build, livraison

  Trabant Christ Emmanuel           Vérifications                            Scénarios de régression, R2, journalisation, validation finale

  Kolié Odile Haoussa               Documentation                            Organisation, R1, R6, DOC3, validation finale

  Touré Karim                       Backlog et projets GitHub                R3, récits Excel, export Apache POI, validation Excel

  Agoua Sopie Doryne Marie-Noëlle   Suivi des itérations et rétrospectives   Diagnostic, R4 prévu, journalisation WARN/ERROR, rapport de refactoring
  ------------------------------------------------------------------------------------------------------------------------------------------------------------------------

Les responsabilités indiquent la répartition du travail, et non une certification de chaque contribution. Les issues, commits et Pull Requests constituent les preuves de réalisation. R4 a été complété par Brian Kelome dans la PR #86.

## 3. Planification en cinq phases

  -------------------------------------------------------------------------------------------------------
  Phase                   Période interne prévue   Objectif
  ----------------------- ------------------------ ------------------------------------------------------
  1                       26--27 novembre          Références, diagnostic, backlog et organisation

  2                       28--30 novembre          Refactoring et non-régression

  3                       1--2 décembre            Migration Maven et compatibilité

  4                       2--3 décembre            Journalisation et export Excel

  5                       3--5 décembre            Documentation, validation, distribution et livraison
  -------------------------------------------------------------------------------------------------------

Ces dates constituent le planning interne, et non des échéances officielles ni un relevé de présence.

## 4. Répartition des 27 tâches

La numérotation ci-dessous est celle du planning interne ; elle ne correspond pas nécessairement aux numéros GitHub.

  -------------------------------------------------------------------------------------------------------------------------------------------
  N°                Travail                                 Responsable prévu                    Situation au 4 décembre
  ----------------- --------------------------------------- ------------------------------------ --------------------------------------------
  1                 S1 --- Références v1.0.0                Brian, Emmanuel                      Références disponibles

  2                 S2 --- Scénarios et scripts             Emmanuel                             9 scénarios validés

  3                 Diagnostic des mauvaises odeurs         Doryne, équipe                       Rapport disponible

  4                 Récits utilisateur Excel                Karim                                Fonctionnalité intégrée

  5                 Organisation initiale                   Odile                                Document initial disponible

  6                 R1 --- Renommage                        Odile                                PR 44 intégrée

  7                 R2 --- Extraction de méthodes           Emmanuel                             PR 47 intégrée

  8                 R3 --- Valeurs magiques                 Karim                                PR 43 intégrée

  9                 R4 --- Séparation des responsabilités   Doryne                               Complété par Brian, PR #86

  10                R5 --- Duplications                     Brian                                PR 46 intégrée

  11                R6 --- Code mort                        Odile                                PR 45 intégrée

  12                B1 --- Migration Maven                  Brian                                Intégrée

  13                B2 --- Wrapper et fichiers ignorés      Odile (prévu), Brian (intégration)   Wrapper disponible

  14                B3 --- Compatibilité des données        Brian                                Test antérieur réussi

  15                C1a --- Journalisation INFO             Emmanuel                             Intégrée

  16                C1b --- WARN et ERROR                   Doryne                               Présence constatée, couverture à compléter

  17                C2 --- Pont Log4j vers SLF4J            Doryne (prévu)                       Corrigé par Brian, commit 9ab6432

  18                C3 --- Export Excel                     Karim                                Intégré

  19                D1 --- JAR autonome                     Brian                                PR 76 intégrée

  20                DOC1 --- Refactoring                    Doryne                               PR 78 intégrée

  21                DOC2 --- Build et README                Brian                                PR 77 intégrée

  22                V1 --- Logs et régression               Emmanuel                             PR 81 intégrée ; anomalies résiduelles

  23                V2 --- Validation Excel                 Karim                                PR 79 intégrée ; 8/8 fonctionnels

  24                DOC3 --- Organisation et vérification   Odile                                Actualisation et revue en cours

  25                V3 --- Clone propre                     Emmanuel, Odile                      Validation finale attendue

  26                D2 --- Tag et Release                   Brian                                À réaliser

  27                L1 --- Livraison finale                 Brian                                À réaliser
  -------------------------------------------------------------------------------------------------------------------------------------------

## 5. Outils et processus de contribution

GitHub Issues assure le suivi des tâches et des critères d'acceptation. Le backlog conserve le périmètre fonctionnel. Chaque contribution doit être réalisée sur une branche dédiée, puis soumise à une Pull Request vers `main`.

1.  Consulter l'issue et confirmer son périmètre.
2.  Vérifier que le répertoire de travail est propre et actualiser `main`.
3.  Créer une branche dédiée à la tâche.
4.  Modifier uniquement les fichiers nécessaires.
5.  Compiler et exécuter les tests pertinents.
6.  Créer des commits descriptifs et pousser la branche.
7.  Ouvrir une Pull Request, demander une revue et traiter les observations.
8.  Fusionner après validation, puis actualiser l'issue et la documentation.

Ne pas utiliser `git push --force` sur `main`. Sauvegarder les modifications locales avant une opération de rebase. Après une intégration, rejouer les scénarios de régression.

Exemples de préfixes de commits : `refactor:`, `build:`, `test:`, `docs:`, `fix:`. Les branches `build/D1-fat-jar`, `docs/DOC2-build-readme` et `docs/DOC3-organisation-verification` illustrent la séparation des travaux.

## 6. Coordination des fichiers

  Fichier                       Responsabilité                Risque de conflit
  ----------------------------- ----------------------------- -------------------
  Main.java                     Démarrage                     Faible
  ConsoleUI.java                Menu et saisies               Élevé
  Tache.java                    Modèle métier                 Moyen
  Priorite.java / Statut.java   Valeurs métier                Moyen
  GestionnaireTaches.java       Gestion des tâches            Élevé
  GestionFichier.java           Persistance                   Moyen
  ExportExcel.java              Export XLSX                   Moyen
  pom.xml                       Construction et dépendances   Élevé
  verification/                 Scripts et références         Élevé

Annoncer les méthodes modifiées dans les issues et PR. Éviter de remplacer intégralement les fichiers d'un coéquipier. Préférer des intégrations régulières et de petite taille.

## 7. Traçabilité des intégrations

  Travail                           Référence GitHub
  --------------------------------- -----------------------
  Refactorings R1, R2, R3, R5, R6   PR 44, 47, 43, 46, 45
  Migration Maven                   PR 51
  Journalisation INFO               PR 59
  Export Excel                      PR 61
  Intégration des tests             PR 62
  JAR autonome                      PR 76
  Build et README                   PR 77
  Rapport de refactoring            PR 78
  Validation Excel                  PR 79
  Journalisation et régression      PR 81
  Déplacement des documents DOC3    Commit `2337567`

Les PR sont consultables dans [le dépôt GitHub](https://github.com/brianklm/TaskFlow_Equipe10_new/pulls?q=is%3Apr). Le commit `3080770` constitue la base intégrée utilisée pour les vérifications du 4 décembre à 09 h 45. Le déplacement DOC3 a été effectué sur une branche distincte, sans modification du contenu initial.

## 8. Suivi des itérations et difficultés

  ------------------------------------------------------------------------------------------------------------------------------------
  Phase                   Travail observé                    Difficulté ou décision
  ----------------------- ---------------------------------- -------------------------------------------------------------------------
  1                       Conservation des références MP1    Préserver le tag v1.0.0

  2                       Refactorings et tests              Contrôler les conflits et les différences de sortie

  3                       Migration Maven                    Adapter les chemins et les scripts sans casser la persistance

  4                       Logs et Excel                      Conserver la sortie console historique, sauf ajout du menu Excel

  5                       JAR, documentation et validation   Traiter les anomalies de logs, vérifier les licences et le clone propre
  ------------------------------------------------------------------------------------------------------------------------------------

Le conflit du rapport de refactoring a été traité avant la fusion de la PR 78. Les vérifications du 4 décembre montrent 9/9 scénarios de régression et 10/10 tests JUnit réussis. Le rapport Excel du 3 décembre établit 8/8 scénarios fonctionnels conformes.

Les dates et participants des réunions ou rétrospectives non documentées ne sont pas inventés. Les traces Git servent de suivi des travaux réalisés.

## 9. Règles de revue et qualité

Vérifier les critères d'acceptation, la compilation, les tests, les chemins de fichiers, la lisibilité du code et l'absence de données personnelles dans les logs. Ne fermer une issue qu'après validation et intégration. Les tests de non-régression doivent rester reproductibles. Les changements intentionnels de sortie doivent être documentés sans modifier les références historiques.

## 10. Livrables

  Livrable                    Emplacement
  --------------------------- --------------------------------------------------------------
  Présentation et exécution   [README](../README.md)
  Backlog                     [backlog.md](../backlog.md)
  Diagnostic                  [diagnostic.md](diagnostic.md)
  Refactoring                 [refactoring.md](refactoring.md)
  Construction                [build.md](build.md)
  Vérifications               [verification.md](verification.md)
  Organisation                organisation.md
  Validation Excel            [Rapport V2](RAPPORT_VALIDATION_ISSUE23.md)
  Scripts et références       [verification/](../verification/)
  JAR                         `target/taskflow-1.1.0.jar` (construction actuelle)

## 11. Conditions de livraison finale

-   [ ] Confirmer R4 et les contributions exigées de chaque membre.
-   [x] Corriger ou traiter les anomalies de journalisation et le pont Log4j.
-   [ ] Vérifier les licences du JAR distribué.
-   [ ] Valider depuis un clone propre et confirmer les résultats CI.
-   [ ] Relire et intégrer DOC3, actualiser les liens README.
-   [ ] Passer le POM à la version finale 1.1.0 et valider la construction.
-   [ ] Créer le tag annoté v1.1.0 sur le commit final intégré, sans modifier v1.0.0.
-   [ ] Publier la Release et son JAR, préparer et vérifier l'archive de remise.

## 12. Conclusion

L'équipe a intégré les principales évolutions de TaskFlow et dispose de résultats fonctionnels positifs. La livraison définitive reste conditionnée par les vérifications et corrections indiquées ci-dessus. La documentation doit être actualisée après la validation du commit final.


## Complément de livraison finale

Brian Kelome a assuré les corrections finales :

- C2 : commit 9ab6432.
- Journalisation et export : commit 5c45e52.
- Licences et notices : commit 5586fb1.
- Confidentialité : commit 01bf5d3.
- R4 : commit ff3301a, PR #86.
- Fusion R4 : commit 04edced.

Les contributions initialement prévues sont distinguées des réalisations effectivement constatées.
