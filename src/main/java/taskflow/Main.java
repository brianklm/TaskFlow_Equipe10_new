package taskflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        logger.info("Démarrage de TaskFlow");

        System.out.println(
                "TASKFLOW — Gestion des tâches"
        );

        GestionnaireTaches gestionnaire;

        try {

            gestionnaire =
                    GestionFichier.charger();

                    logger.info("Chargement des données terminé : {} tache(s)", gestionnaire.nombreTaches());

            if (gestionnaire.nombreTaches() == 0) {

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
                        gestionnaire.nombreTaches()
                                + " tâches chargées avec succès."
                );
            }

        } catch (IOException e) {

                logger.info("Démarrage interrompu : échec du chargement des données");

                System.out.println(
                        "\nErreur : le fichier de données est illisible ou mal formé."
                );

                System.out.println(
                        "Démarrage interrompu. "
                        + "Le fichier n'a pas été modifié."
                );
                
                return;
        }
        
        ConsoleUI console =

                new ConsoleUI(gestionnaire);

        console.demarrer();
    }
}