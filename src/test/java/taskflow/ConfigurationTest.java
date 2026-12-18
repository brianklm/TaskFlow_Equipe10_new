package taskflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationTest {

    @TempDir
    Path dossierTemporaire;

    @Test
    @DisplayName("L'environnement par defaut est dev")
    void environnementParDefaut() throws IOException {

        // Arrange
        Map<String, String> env = Map.of(
                "RAPPORTS_CLE", "fictif");

        // Act
        Configuration config = Configuration.charger(
                null, env, new Properties());

        // Assert
        assertAll(
            () -> assertEquals("dev", config.getEnvironnement()),
            () -> assertEquals("data/taches.txt",
                    config.obtenir("taskflow.donnees")),
            () -> assertEquals("exports",
                    config.obtenir("taskflow.exports")),
            () -> assertEquals("http://localhost:8080/rapports",
                    config.obtenir("rapports.url"))
        );
    }

    @Test
    @DisplayName("Chargement de l'environnement test")
    void environnementTest() throws IOException {

        Configuration config = Configuration.charger(
                null,
                Map.of("APP_ENV", "test",
                       "RAPPORTS_CLE", "fictif"),
                new Properties());

        assertAll(
            () -> assertEquals("test", config.getEnvironnement()),
            () -> assertEquals(
                "https://rapports-test.example.com/rapports",
                config.obtenir("rapports.url"))
        );
    }

    @Test
    @DisplayName("Chargement de l'environnement prod")
    void environnementProd() throws IOException {

        Configuration config = Configuration.charger(
                null,
                Map.of("APP_ENV", "prod",
                       "RAPPORTS_CLE", "fictif"),
                new Properties());

        assertAll(
            () -> assertEquals("prod", config.getEnvironnement()),
            () -> assertEquals(
                "https://rapports.example.com/rapports",
                config.obtenir("rapports.url"))
        );
    }

    @Test
    @DisplayName("Une variable remplace le fichier properties")
    void prioriteVariableEnvironnement() throws IOException {

        Configuration config = Configuration.charger(
                null,
                Map.of("APP_ENV", "test",
                       "RAPPORTS_CLE", "fictif",
                       "RAPPORTS_URL", "https://autre.example.com"),
                new Properties());

        assertEquals("https://autre.example.com",
                config.obtenir("rapports.url"));
    }

    @Test
    @DisplayName("Le parametre JVM est prioritaire")
    void prioriteParametreJVM() throws IOException {

        Properties parametres = new Properties();
        parametres.setProperty(
                "rapports.url", "https://jvm.example.com");

        Configuration config = Configuration.charger(
                null,
                Map.of("APP_ENV", "prod",
                       "RAPPORTS_CLE", "fictif",
                       "RAPPORTS_URL", "https://env.example.com"),
                parametres);

        assertEquals("https://jvm.example.com",
                config.obtenir("rapports.url"));
    }

    @Test
    @DisplayName("Lecture du fichier env local")
    void lectureFichierEnv() throws IOException {

        Path fichier = dossierTemporaire.resolve(".env");

        Files.writeString(fichier,
                "APP_ENV=test\n"
                + "TASKFLOW_DONNEES=data/test.txt\n"
                + "RAPPORTS_CLE=fictif\n");

        Configuration config = Configuration.charger(
                fichier, Map.of(), new Properties());

        assertAll(
            () -> assertEquals("test", config.getEnvironnement()),
            () -> assertEquals("data/test.txt",
                    config.obtenir("taskflow.donnees"))
        );
    }

    @Test
    @DisplayName("Un secret absent interdit le demarrage")
    void secretAbsent() {

        IllegalStateException erreur = assertThrows(
                IllegalStateException.class,
                () -> Configuration.charger(
                        null, Map.of(), new Properties()));

        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"));
    }

    @Test
    @DisplayName("Un secret vide interdit le demarrage")
    void secretVide() {

        IllegalStateException erreur = assertThrows(
                IllegalStateException.class,
                () -> Configuration.charger(
                        null,
                        Map.of("RAPPORTS_CLE", " "),
                        new Properties()));

        assertTrue(erreur.getMessage().contains("RAPPORTS_CLE"));
    }

    @Test
    @DisplayName("Un environnement inconnu est refuse")
    void environnementInconnu() {

        IllegalStateException erreur = assertThrows(
                IllegalStateException.class,
                () -> Configuration.charger(
                        null,
                        Map.of("APP_ENV", "inconnu",
                               "RAPPORTS_CLE", "fictif"),
                        new Properties()));

        assertTrue(erreur.getMessage().contains("APP_ENV"));
    }
}
