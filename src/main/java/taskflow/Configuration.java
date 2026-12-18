package taskflow;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public class Configuration {

    private final Map<String, String> valeurs;
    private final String environnement;

    private static final Map<String, String> VARIABLES = Map.of(
        "taskflow.donnees", "TASKFLOW_DONNEES",
        "taskflow.exports", "TASKFLOW_EXPORTS",
        "rapports.url", "RAPPORTS_URL",
        "rapports.cle", "RAPPORTS_CLE"
    );

    private Configuration(Map<String, String> valeurs,
                          String environnement) {
        this.valeurs = Map.copyOf(valeurs);
        this.environnement = environnement;
    }

    public static Configuration charger(
            Path fichierEnv,
            Map<String, String> variables,
            Properties parametres
    ) throws IOException {

        Map<String, String> env = new HashMap<>();

        // Lecture du fichier .env local
        if (fichierEnv != null && Files.exists(fichierEnv)) {
            Properties proprietes = new Properties();

            try (var lecteur = Files.newBufferedReader(fichierEnv)) {
                proprietes.load(lecteur);
            }

            for (String cle : proprietes.stringPropertyNames()) {
                env.put(cle, proprietes.getProperty(cle).trim());
            }
        }

        // Les variables du système remplacent celles du .env
        env.putAll(variables);

        // Sélection de l'environnement
        String environnement = env.getOrDefault("APP_ENV", "dev");

        if (!Set.of("dev", "test", "prod").contains(environnement)) {
            throw new IllegalStateException(
                "APP_ENV invalide : choisir dev, test ou prod."
            );
        }

        Map<String, String> valeurs = new HashMap<>();

        // Priorité 4 : configuration de base
        chargerRessource("application.properties", valeurs);

        // Priorité 3 : configuration de l'environnement
        chargerRessource(
            "application-" + environnement + ".properties",
            valeurs
        );

        // Priorité 2 : variables d'environnement
        for (var entree : VARIABLES.entrySet()) {
            String cle = entree.getKey();
            String variable = entree.getValue();

            if (env.containsKey(variable)) {
                valeurs.put(cle, env.get(variable));
            }
        }

        // Priorité 1 : paramètres JVM -D
        for (String cle : VARIABLES.keySet()) {
            if (parametres.containsKey(cle)) {
                valeurs.put(cle, parametres.getProperty(cle));
            }
        }

        Configuration configuration =
            new Configuration(valeurs, environnement);

        // Vérification obligatoire du secret
        configuration.obtenirSecretObligatoire("rapports.cle");

        return configuration;
    }

    private static void chargerRessource(
            String nom,
            Map<String, String> valeurs
    ) throws IOException {

        Properties proprietes = new Properties();

        try (InputStream flux =
                Configuration.class.getClassLoader()
                    .getResourceAsStream(nom)) {

            if (flux == null) {
                throw new IOException(
                    "Fichier de configuration introuvable : " + nom
                );
            }

            proprietes.load(flux);
        }

        for (String cle : proprietes.stringPropertyNames()) {
            valeurs.put(cle, proprietes.getProperty(cle));
        }
    }

    public String obtenir(String cle) {
        return valeurs.get(cle);
    }

    public String getEnvironnement() {
        return environnement;
    }

    public String obtenirSecretObligatoire(String cle) {
        String secret = valeurs.get(cle);

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                "Secret obligatoire manquant : RAPPORTS_CLE"
            );
        }

        return secret;
    }

    public Path getFichierDonnees() {
        return Path.of(obtenir("taskflow.donnees"));
    }

    public Path getDossierExports() {
        return Path.of(obtenir("taskflow.exports"));
    }
}
