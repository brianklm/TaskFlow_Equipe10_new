package taskflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Path;

public class Main {

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        Configuration configuration;

        // Charger et valider la configuration
        try {
            configuration = Configuration.charger(
                    Path.of(".env"),
                    System.getenv(),
                    System.getProperties()
            );

            // Valider les chemins avant le demarrage
            configuration.getFichierDonnees();
            configuration.getDossierExports();

        } catch (IllegalStateException e) {
            System.err.println("Erreur de configuration : "
                    + e.getMessage());
            logger.error("Configuration invalide");
            System.exit(1);
            return;

        } catch (IOException | IllegalArgumentException e) {
            System.err.println(
                    "Erreur : configuration illisible ou invalide."
            );
            logger.error("Echec du chargement de la configuration");
            System.exit(1);
            return;
        }

        logger.info("Demarrage de TaskFlow");

        logger.info("Environnement : {}",
                configuration.getEnvironnement());

        ConsoleUI.afficherBienvenue();

        GestionnaireTaches gestionnaire;

        try {
            gestionnaire = GestionFichier.charger(
                    configuration.getFichierDonnees()
            );

            logger.info(
                    "Chargement des données terminé : {} tâche(s)",
                    gestionnaire.nombreTaches()
            );

            ConsoleUI.afficherResultatChargement(
                    gestionnaire.nombreTaches()
            );

        } catch (IOException e) {
            logger.error("Échec du chargement des données");
            ConsoleUI.afficherErreurChargement();
            return;
        }

        ConsoleUI console = new ConsoleUI(
                gestionnaire,
                configuration
        );

        console.demarrer();
    }
}
