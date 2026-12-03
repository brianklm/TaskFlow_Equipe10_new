package taskflow;

import java.io.*;
import java.time.LocalDate;
import java.util.List;
<<<<<<< HEAD:Source/taskflow/GestionFichier.java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GestionFichier {
    private static final Logger logger =
        LoggerFactory.getLogger(GestionFichier.class);
=======

public class GestionFichier {
>>>>>>> origin/main:src/main/java/taskflow/GestionFichier.java

    private static final String FICHIER = "data/taches.txt";

    public static void sauvegarder(List<Tache> taches) throws IOException {

        File fichier = new File(FICHIER);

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
        }
    }

    public static GestionnaireTaches charger()
            throws IOException {

        GestionnaireTaches gestionnaire =
                new GestionnaireTaches();

        File fichier = new File(FICHIER);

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
<<<<<<< HEAD:Source/taskflow/GestionFichier.java
                            terminee
=======
                            terminee ? Statut.TERMINEE : Statut.A_FAIRE
>>>>>>> origin/main:src/main/java/taskflow/GestionFichier.java
                    );

                    gestionnaire.ajouterTacheChargee(tache);

                } catch (Exception e) {

                    throw new IOException(
                            "Le fichier de données est illisible ou mal formé."
                    );
                }
            }
<<<<<<< HEAD:Source/taskflow/GestionFichier.java
        }catch (IOException e) {
            logger.error("Échec du chargement des données depuis le fichier.");
            throw e;
=======
>>>>>>> origin/main:src/main/java/taskflow/GestionFichier.java
        }

        return gestionnaire;
    }
}
