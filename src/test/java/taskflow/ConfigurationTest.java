
package taskflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationTest {

    @TempDir
    Path dossierTemporaire;

    // Test 1 : configuration par défaut
    @Test
    void testConfigurationParDefaut() throws IOException {

        Configuration config = Configuration.charger(
                null,
                Map.of()
        );

        assertEquals(
                "data/taches.txt",
                config.obtenir("TASKFLOW_DATA_FILE")
        );
    }

    // Test 2 : remplacement par le fichier .env
    @Test
    void testRemplacementParFichierEnv() throws IOException {

        Path fichierEnv = dossierTemporaire.resolve(".env");

        Files.writeString(
                fichierEnv,
                "TASKFLOW_DATA_FILE=data/personnalise.txt\n"
        );

        Configuration config = Configuration.charger(
                fichierEnv,
                Map.of()
        );

        assertEquals(
                "data/personnalise.txt",
                config.obtenir("TASKFLOW_DATA_FILE")
        );
    }

    // Test 3 : priorité des variables d'environnement
    @Test
    void testPrioriteVariablesEnvironnement() throws IOException {

        Path fichierEnv = dossierTemporaire.resolve(".env");

        Files.writeString(
                fichierEnv,
                "TASKFLOW_DATA_FILE=data/fichier.txt\n"
        );

        Configuration config = Configuration.charger(
                fichierEnv,
                Map.of(
                        "TASKFLOW_DATA_FILE",
                        "data/environnement.txt"
                )
        );

        assertEquals(
                "data/environnement.txt",
                config.obtenir("TASKFLOW_DATA_FILE")
        );
    }

    // Test 4 : secret obligatoire manquant
    @Test
    void testSecretManquant() throws IOException {

        Configuration config = Configuration.charger(
                null,
                Map.of()
        );

        assertThrows(
                IllegalStateException.class,
                () -> config.obtenirSecretObligatoire("TASKFLOW_API_KEY")
        );
    }
}
