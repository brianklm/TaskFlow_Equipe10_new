package taskflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;

public class Main {

    private static final Logger logger =
            LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        logger.info("Démarrage de TaskFlow");

        ConsoleUI.afficherBienvenue();

        GestionnaireTaches gestionnaire;

        try {
            gestionnaire = GestionFichier.charger();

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

        ConsoleUI console = new ConsoleUI(gestionnaire);
        console.demarrer();
    }
}
