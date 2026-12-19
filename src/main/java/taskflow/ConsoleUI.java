package taskflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ConsoleUI {

    private static final Logger logger = LoggerFactory.getLogger(ConsoleUI.class);

    private final GestionnaireTaches gestionnaire;
    private final Scanner scanner;
    private final Configuration configuration;
    private final Path fichierDonnees;
    private final Path fichierExport;

    public ConsoleUI(GestionnaireTaches gestionnaire,
                     Configuration configuration) {
        this.gestionnaire = gestionnaire;
        this.configuration = configuration;
        this.scanner = new Scanner(System.in);
        this.fichierDonnees = configuration.getFichierDonnees();
        this.fichierExport = configuration.getDossierExports()
                .resolve("taches.xlsx");
    }


    public static void afficherBienvenue() {
        System.out.println("TASKFLOW — Gestion des tâches");
    }

    public static void afficherResultatChargement(int nombre) {
        if (nombre == 0) {
            System.out.println(
                    "\nAucun fichier de données trouvé "
                    + "ou aucune tâche enregistrée."
            );
            System.out.println(
                    "L'application démarre avec une liste vide."
            );
        } else {
            System.out.println(
                    "\nChargement du fichier de données..."
            );
            System.out.println(
                    nombre + " tâches chargées avec succès."
            );
        }
    }

    public static void afficherErreurChargement() {
        System.out.println(
                "\nErreur : le fichier de données est illisible ou mal formé."
        );
        System.out.println(
                "Démarrage interrompu. "
                + "Le fichier n'a pas été modifié."
        );
    }

    public void demarrer() {

        int choixMenu = -1;

        while (choixMenu != 0) {

            afficherMenu();

            System.out.print("Votre choix : ");

            String saisieMenu = scanner.nextLine();

            try {
                choixMenu = Integer.parseInt(saisieMenu);
            } catch (NumberFormatException e) {
                logger.warn("Saisie invalide dans le menu principal");
                System.out.println("Erreur : choix invalide.");
                continue;
            }

            switch (choixMenu) {

                case 1:
                    ajouterTache();
                    break;

                case 2:
                    afficherTaches();
                    break;

                case 3:
                    terminerTache();
                    break;

                case 4:
                    modifierPriorite();
                    break;

                case 5:
                    gererEcheance();
                    break;

                case 6:
                    sauvegarder();
                    break;

                case 7:
                    exporterExcel();
                    break;

                case 8:
                    afficherResume();
                    break;

                case 0:
                    logger.info("Fermeture de TaskFlow");

                    System.out.println("\nFermeture de TaskFlow.");
                    System.out.println("Au revoir !");
                    break;

                default:
                    logger.warn("Choix de menu principal invalide");
                    System.out.println("Erreur : choix invalide.");
            }
        }
    }

    private void afficherMenu() {

        System.out.println();
        System.out.println("TASKFLOW — Gestion des tâches");
        System.out.println();
        System.out.println("1. Ajouter une tâche");
        System.out.println("2. Afficher les tâches");
        System.out.println("3. Marquer une tâche comme terminée");
        System.out.println("4. Modifier la priorité d'une tâche");
        System.out.println("5. Gérer l'échéance d'une tâche");
        System.out.println("6. Sauvegarder les données");
        System.out.println("7. Exporter vers Excel");
        System.out.println("8. Envoyer le résumé des tâches");
        System.out.println("0. Quitter");
        System.out.println();
    }

    // ==============================
    // AJOUTER UNE TÂCHE
    // ==============================

    private void ajouterTache() {

        System.out.println("\nAJOUTER UNE TÂCHE\n");

        String titre = demanderTitre();

        if (titre == null) {
            return;
        }

        Priorite priorite = demanderPriorite();

        if (priorite == null) {
            return;
        }

        LocalDate dateEcheance;

        try {

            dateEcheance = demanderEcheance();

        } catch (DateTimeParseException e) {

            logger.warn("Échéance invalide lors de l'ajout d'une tâche");

            System.out.println(
                    "Erreur : date ou format invalide."
            );

            System.out.println(
                    "Le format attendu est AAAA-MM-JJ."
            );

            return;
        }

        Tache tache = gestionnaire.ajouterTache(
                titre,
                priorite,
                dateEcheance
        );

        logger.info("Tâche ajoutée avec succès");

        System.out.println(
                "\nTâche ajoutée avec succès."
        );

        afficherDetails(tache);
    }

    private String demanderTitre() {

        System.out.print("Titre : ");

        String titre = scanner.nextLine();

        if (titre.trim().isEmpty()) {

            logger.warn("Tentative d'ajout d'une tâche sans titre");

            System.out.println(
                    "Erreur : le titre est obligatoire."
            );

            return null;
        }

        return titre;
    }

    private Priorite demanderPriorite() {

        System.out.println(
                "\nPriorité : Basse, Normale ou Élevée"
        );

        System.out.println(
                "Appuyez sur Entrée pour choisir Normale."
        );

        System.out.print("Votre priorité : ");

        String textePriorite = scanner.nextLine();

        try {

            return Priorite.depuisTexte(textePriorite);

        } catch (IllegalArgumentException e) {

            logger.warn("Priorité invalide lors de l'ajout d'une tâche");

            System.out.println(
                    "Erreur : " + e.getMessage()
            );

            return null;
        }
    }

    private LocalDate demanderEcheance()
            throws DateTimeParseException {

        System.out.println(
                "\nÉchéance au format AAAA-MM-JJ"
        );

        System.out.println(
                "Appuyez sur Entrée pour ne pas préciser d'échéance."
        );

        System.out.print("Votre échéance : ");

        String texteEcheance = scanner.nextLine();

        if (texteEcheance.trim().isEmpty()) {
            return null;
        }

        return LocalDate.parse(texteEcheance.trim());
    }

    // ==============================
    // AFFICHER
    // ==============================

    private void afficherTaches() {

        System.out.println("\nLISTE DES TÂCHES\n");

        if (gestionnaire.estVide()) {

            System.out.println(
                    "Aucune tâche à afficher."
            );

            return;
        }

        for (Tache tache : gestionnaire.getTaches()) {

            afficherDetails(tache);

            System.out.println("-------------------------");
        }

        System.out.println(
                "Nombre de tâches : "
                        + gestionnaire.nombreTaches()
        );
    }

    // ==============================
    // TERMINER
    // ==============================

    private void terminerTache() {

        System.out.println(
                "\nMARQUER UNE TÂCHE COMME TERMINÉE"
        );

        Integer id = demanderId();

        if (id == null) {
            return;
        }

        Tache tache = trouverTacheOuAfficherErreur(id);

        if (tache == null) {
            return;
        }

        if (tache.isTerminee()) {

            logger.warn("Tentative de terminer une tâche déjà terminée");

            System.out.println(
                    "La tâche " + id
                            + " est déjà terminée."
            );

            return;
        }

        gestionnaire.terminerTache(id);

        logger.info("Tâche marquée comme terminée");

        System.out.println(
                "La tâche « "
                        + tache.getTitre()
                        + " » est maintenant terminée."
        );
    }

    // ==============================
    // PRIORITÉ
    // ==============================

    private void modifierPriorite() {

        System.out.println(
                "\nMODIFIER LA PRIORITÉ"
        );

        Integer id = demanderId();

        if (id == null) {
            return;
        }

        Tache tache = trouverTacheOuAfficherErreur(id);

        if (tache == null) {
            return;
        }

        System.out.println(
                "Priorité actuelle : "
                        + tache.getPriorite()
        );

        System.out.print(
                "Nouvelle priorité : "
        );

        String saisiePriorite = scanner.nextLine();

        try {

            Priorite nouvellePriorite =
                    Priorite.depuisTexte(saisiePriorite);

            Priorite anciennePriorite =
                    tache.getPriorite();

            gestionnaire.modifierPriorite(
                    id,
                    nouvellePriorite
            );

            logger.info("Priorité d'une tâche modifiée");

            System.out.println(
                    "La priorité de la tâche "
                            + id
                            + " a été modifiée : "
                            + anciennePriorite
                            + " → "
                            + nouvellePriorite
                            + "."
            );

        } catch (IllegalArgumentException e) {

            logger.warn("Priorité invalide lors d'une modification");

            System.out.println(
                    "Erreur : la priorité doit être Basse, Normale ou Élevée."
            );

            System.out.println(
                    "La priorité actuelle est conservée."
            );
        }
    }

    // ==============================
    // ÉCHÉANCE
    // ==============================

    private void gererEcheance() {

        System.out.println(
                "\nGÉRER L'ÉCHÉANCE"
        );

        Integer id = demanderId();

        if (id == null) {
            return;
        }

        Tache tache = trouverTacheOuAfficherErreur(id);

        if (tache == null) {
            return;
        }

        System.out.println(
                "Échéance actuelle : "
                        + formaterEcheance(tache)
        );

        System.out.println();

        System.out.println(
                "1. Définir ou modifier l'échéance"
        );

        System.out.println(
                "2. Retirer l'échéance"
        );

        System.out.println(
                "0. Annuler"
        );

        System.out.print(
                "\nVotre action : "
        );

        String actionEcheance = scanner.nextLine();

        switch (actionEcheance) {

            case "1":

                definirEcheance(tache);
                break;

            case "2":

                gestionnaire.retirerEcheance(
                        tache.getId()
                );

                logger.info("Échéance d'une tâche retirée");

                System.out.println(
                        "L'échéance de la tâche "
                                + tache.getId()
                                + " a été retirée."
                );

                break;

            case "0":

                System.out.println(
                        "Opération annulée."
                );

                break;

            default:

                logger.warn("Choix invalide dans le menu des échéances");

                System.out.println(
                        "Erreur : choix invalide."
                );
        }
    }

    private void definirEcheance(Tache tache) {

        System.out.print(
                "Nouvelle échéance : "
        );

        String texteEcheance = scanner.nextLine();

        try {

            LocalDate nouvelleEcheance =
                    LocalDate.parse(texteEcheance);

            gestionnaire.modifierEcheance(
                    tache.getId(),
                    nouvelleEcheance
            );

            logger.info("Échéance d'une tâche définie ou modifiée");

            System.out.println(
                    "L'échéance de la tâche "
                            + tache.getId()
                            + " est maintenant : "
                            + nouvelleEcheance
                            + "."
            );

        } catch (DateTimeParseException e) {

            logger.warn("Date invalide lors de la modification d'une échéance");

            System.out.println(
                    "Erreur : « "
                            + texteEcheance
                            + " » n'est pas une date valide."
            );

            System.out.println(
                    "Le format attendu est AAAA-MM-JJ."
            );

            System.out.println(
                    "L'échéance actuelle est conservée."
            );
        }
    }

    // ==============================
    // SAUVEGARDE
    // ==============================

    private void sauvegarder() {

        System.out.println(
                "\nSAUVEGARDE DES DONNÉES"
        );

        try {

            GestionFichier.sauvegarder(
                    gestionnaire.getTaches(),
                    fichierDonnees
            );

            logger.info(
                    "Sauvegarde des données réussies : {} tâche(s)",
                    gestionnaire.nombreTaches()
            );

            System.out.println(
                    "\nSauvegarde réussie : "
                            + gestionnaire.nombreTaches()
                            + " tâches enregistrées."
            );

        } catch (IOException e) {

            logger.error("Échec de la sauvegarde des données");

            System.out.println(
                    "Erreur : impossible d'écrire dans le fichier de données."
            );

            System.out.println(
                    "Les modifications n'ont pas été sauvegardées."
            );
        }
    }

    // ==============================
    // EXPORT EXCEL (C3)
    // ==============================

    // ==============================
    // RÉSUMÉ DES TÂCHES (B3)
    // ==============================

    private void afficherResume() {

        ServiceRapports service = new ServiceRapports(
                configuration.obtenir("rapports.url"),
                configuration.obtenirSecretObligatoire("rapports.cle")
        );

        System.out.println("\nRÉSUMÉ DES TÂCHES\n");

        for (String ligne : service.envoyerResume(gestionnaire, LocalDate.now())) {
            System.out.println(ligne);
        }
    }

    private void exporterExcel() {

        System.out.println(
                "\nEXPORTER VERS EXCEL"
        );

        try {

            demanderNomEtExporter();

        } catch (NoClassDefFoundError e) {

            logger.error("Échec de l'export Excel : dépendance indisponible");

            // Lancement avec le JAR simple : Apache POI absent du classpath.
            System.out.println(
                    "Erreur : la bibliothèque Apache POI est introuvable."
            );

            System.out.println(
                    "Lancez TaskFlow avec ses dépendances (voir README, section Export Excel)."
            );
        }
    }

    private void demanderNomEtExporter() {

        System.out.println(
                "Appuyez sur Entrée pour utiliser "
                        + fichierExport + "."
        );

        System.out.print(
                "Nom du fichier : "
        );

        Path fichier;

        try {

            fichier = ExportExcel.cheminDepuisSaisie(
                    scanner.nextLine(),
                    fichierExport
            );

        } catch (InvalidPathException e) {

            logger.error("Échec de l'export Excel : chemin invalide");

            System.out.println(
                    "Erreur : le chemin du fichier est invalide."
            );

            System.out.println(
                    "Vérifiez le chemin saisi. Aucun fichier n'a été créé."
            );

            return;
        }

        try {

            int nombre = ExportExcel.exporter(
                    gestionnaire.getTaches(),
                    fichier,
                    fichierExport
            );

            // A1 : journalisation d'un export réussi
            logger.info("Export Excel réussi : {} tâche(s)", nombre);

            System.out.println(
                    "Export réussi : " + fichier
                            + " (" + nombre + " tâche(s))"
            );

        } catch (NoSuchFileException e) {

            // A2 : journalisation d'un dossier introuvable
            logger.error("Échec de l'export Excel : dossier introuvable");

            System.out.println(
                    "Erreur : le dossier de « " + fichier
                            + " » est introuvable."
            );

            System.out.println(
                    "Vérifiez le chemin saisi. Aucun fichier n'a été créé."
            );

        } catch (IOException e) {

            // A2 : journalisation d'une erreur d'écriture
            logger.error("Échec de l'export Excel : erreur d'écriture");

            System.out.println(
                    "Erreur : impossible d'écrire le fichier « "
                            + fichier + " »."
            );

            System.out.println(
                    "S'il est ouvert dans Excel, fermez-le puis réessayez."
            );
        }
    }

    // ==============================
    // UTILITAIRES
    // ==============================

    private Integer demanderId() {

        System.out.print(
                "\nIdentifiant de la tâche : "
        );

        try {

            return Integer.parseInt(
                    scanner.nextLine()
            );

        } catch (NumberFormatException e) {

            logger.warn("Identifiant de tâche non numérique");

            System.out.println(
                    "Erreur : l'identifiant doit être un nombre."
            );

            return null;
        }
    }

    // R5 : centralisation de la recherche d'une tâche
    private Tache trouverTacheOuAfficherErreur(int id) {

        Tache tache = gestionnaire.trouverTache(id);

        if (tache == null) {

            logger.warn("Aucune tâche trouvée pour l'identifiant {}", id);

            System.out.println(
                    "Erreur : aucune tâche ne correspond à l'identifiant "
                            + id + "."
            );
        }

        return tache;
    }

    // R5 : centralisation du formatage de l'échéance
    private String formaterEcheance(Tache tache) {

        return tache.getEcheance() == null
                ? "Aucune"
                : tache.getEcheance().toString();
    }

    private void afficherDetails(Tache tache) {

        System.out.println();

        System.out.println(
                "Identifiant : " + tache.getId()
        );

        System.out.println(
                "Titre : " + tache.getTitre()
        );

        System.out.println(
                "Priorité : " + tache.getPriorite()
        );

        System.out.println(
                "Échéance : "
                        + formaterEcheance(tache)
        );

        System.out.println(
                "Statut : " + tache.getStatut()
        );
    }
}