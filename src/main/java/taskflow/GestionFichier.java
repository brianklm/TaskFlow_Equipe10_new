package taskflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.time.LocalDate;
import java.nio.file.Path;
import java.util.List;

public class GestionFichier {

    private static final Logger logger = LoggerFactory.getLogger(GestionFichier.class);

    private static final Path FICHIER = Path.of("data", "taches.txt");

    public static void sauvegarder(List<Tache> taches) throws IOException {
        sauvegarder(taches, FICHIER);
    }

    public static void sauvegarder(List<Tache> taches, Path chemin)
            throws IOException {

        File fichier = chemin.toFile();

        File dossier = fichier.getParentFile();

        if (dossier != null && !dossier.exists()) {
            dossier.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(
                new FileWriter(fichier))) {

            for (Tache tache : taches) {

                String echeance = tache.getEcheance() == null
                        ? ""
                        : tache.getEcheance().toString();

                writer.println(
                        tache.getId() + ";"
                                + tache.getTitre() + ";"
                                + tache.getPriorite().name() + ";"
                                + echeance + ";"
                                + tache.isTerminee()
                );
            }

            if (writer.checkError()) {
                throw new IOException("Erreur lors de l'écriture dans le fichier de données.");
            }
        }

        logger.info("Sauvegarde des données terminée : {} tâche(s)", taches.size());
    }

    public static GestionnaireTaches charger()
            throws IOException {
        return charger(FICHIER);
    }

    public static GestionnaireTaches charger(Path chemin)
            throws IOException {

        GestionnaireTaches gestionnaire =
                new GestionnaireTaches();

        File fichier = chemin.toFile();

        if (!fichier.exists()) {
            return gestionnaire;
        }

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(fichier))) {

            String ligne;

            while ((ligne = reader.readLine()) != null) {

                if (ligne.trim().isEmpty()) {
                    continue;
                }

                String[] parties = ligne.split(";", -1);

                if (parties.length != 5) {
                    throw new IOException(
                            "Le fichier de données est mal formé."
                    );
                }

                try {

                    int id = Integer.parseInt(parties[0]);

                    String titre = parties[1];

                    Priorite priorite =
                            Priorite.valueOf(parties[2]);

                    LocalDate echeance = null;

                    if (!parties[3].isEmpty()) {
                        echeance =
                                LocalDate.parse(parties[3]);
                    }

                    boolean terminee =
                            Boolean.parseBoolean(parties[4]);

                    Tache tache = new Tache(
                            id,
                            titre,
                            priorite,
                            echeance,
                            terminee ? Statut.TERMINEE : Statut.A_FAIRE
                    );

                    gestionnaire.ajouterTacheChargee(tache);

                } catch (Exception e) {

                    throw new IOException(
                            "Le fichier de données est illisible ou mal formé."
                    );
                }
            }
        }

        logger.info("Lecture du fichier terminée : {} tâche(s)", gestionnaire.nombreTaches());

        return gestionnaire;
    }
}
