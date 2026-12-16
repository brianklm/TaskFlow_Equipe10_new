

package taskflow;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class Configuration {

    private final Map<String, String> valeurs;

    private Configuration(Map<String, String> valeurs) {
        this.valeurs = valeurs;
    }

    public static Configuration charger(
            Path fichierEnv,
            Map<String, String> environnement
    ) throws IOException {

        Map<String, String> valeurs = new HashMap<>();

        // 1. Valeurs par défaut
        valeurs.put("TASKFLOW_DATA_FILE", "data/taches.txt");

        // 2. Charger le fichier .env s'il existe
        if (fichierEnv != null && Files.exists(fichierEnv)) {
            Properties proprietes = new Properties();

            try (var lecteur = Files.newBufferedReader(fichierEnv)) {
                proprietes.load(lecteur);
            }

            for (String cle : proprietes.stringPropertyNames()) {
                valeurs.put(cle, proprietes.getProperty(cle).trim());
            }
        }

        // 3. Les variables système sont prioritaires
        if (environnement != null) {
            valeurs.putAll(environnement);
        }

        return new Configuration(valeurs);
    }

    public String obtenir(String cle) {
        return valeurs.get(cle);
    }

    public String obtenirSecretObligatoire(String cle) {
        String secret = valeurs.get(cle);

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "Le secret obligatoire est manquant : " + cle
            );
        }

        return secret;
    }
}
