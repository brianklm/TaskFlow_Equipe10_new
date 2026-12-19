package taskflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GestionFichierTest {

    @TempDir
    Path dossierTemporaire;

    @Test
    @DisplayName("Sauvegarder une tache dans un nouveau dossier")
    void sauvegarderTache() throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("data/taches.txt");
        Tache tache = new Tache(
            1, "Reviser Java", Priorite.NORMALE,
            LocalDate.of(2026, 12, 20), Statut.A_FAIRE
        );

        // Act
        GestionFichier.sauvegarder(List.of(tache), fichier);

        // Assert
        assertTrue(Files.exists(fichier));
        assertEquals(
            "1;Reviser Java;NORMALE;2026-12-20;false",
            Files.readString(fichier).trim()
        );
    }

    @Test
    @DisplayName("Conserver tous les attributs apres rechargement")
    void sauvegarderEtRecharger() throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.txt");
        LocalDate date = LocalDate.of(2026, 12, 20);

        Tache premiere = new Tache(
            1, "Reviser Java", Priorite.ELEVEE,
            date, Statut.TERMINEE
        );

        Tache seconde = new Tache(
            2, "Lire le cours", Priorite.BASSE,
            null, Statut.A_FAIRE
        );

        GestionFichier.sauvegarder(
            List.of(premiere, seconde), fichier
        );

        // Act
        GestionnaireTaches resultat =
            GestionFichier.charger(fichier);

        // Assert
        assertEquals(2, resultat.nombreTaches());

        Tache t1 = resultat.trouverTache(1);
        Tache t2 = resultat.trouverTache(2);

        assertNotNull(t1);
        assertNotNull(t2);

        assertAll(
            () -> assertEquals(1, t1.getId()),
            () -> assertEquals("Reviser Java", t1.getTitre()),
            () -> assertEquals(Priorite.ELEVEE, t1.getPriorite()),
            () -> assertEquals(date, t1.getEcheance()),
            () -> assertTrue(t1.isTerminee()),
            () -> assertEquals(2, t2.getId()),
            () -> assertEquals("Lire le cours", t2.getTitre()),
            () -> assertEquals(Priorite.BASSE, t2.getPriorite()),
            () -> assertNull(t2.getEcheance()),
            () -> assertFalse(t2.isTerminee())
        );
    }

    @Test
    @DisplayName("Continuer les identifiants apres rechargement")
    void conserverIdentifiants() throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.txt");

        Files.writeString(
            fichier, "7;Ancienne tache;NORMALE;;false\n"
        );

        GestionnaireTaches gestionnaire =
            GestionFichier.charger(fichier);

        // Act
        gestionnaire.ajouterTache(
            "Nouvelle tache", Priorite.NORMALE, null
        );

        // Assert
        assertAll(
            () -> assertEquals(2, gestionnaire.nombreTaches()),
            () -> assertNotNull(gestionnaire.trouverTache(7)),
            () -> assertNotNull(gestionnaire.trouverTache(8))
        );
    }

    @Test
    @DisplayName("Charger un fichier inexistant")
    void fichierInexistant() throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("absent.txt");

        // Act
        GestionnaireTaches resultat =
            GestionFichier.charger(fichier);

        // Assert
        assertTrue(resultat.estVide());
    }

    @Test
    @DisplayName("Sauvegarder et charger une liste vide")
    void listeVide() throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("vide.txt");

        // Act
        GestionFichier.sauvegarder(List.of(), fichier);
        GestionnaireTaches resultat =
            GestionFichier.charger(fichier);

        // Assert
        assertAll(
            () -> assertEquals(0L, Files.size(fichier)),
            () -> assertTrue(resultat.estVide())
        );
    }

    @Test
    @DisplayName("Ignorer les lignes vides")
    void ignorerLignesVides() throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.txt");

        Files.writeString(
            fichier, "\n1;Test;NORMALE;;false\n\n"
        );

        // Act
        GestionnaireTaches resultat =
            GestionFichier.charger(fichier);

        // Assert
        assertEquals(1, resultat.nombreTaches());
    }

    @Test
    @DisplayName("Refuser un fichier avec des champs manquants")
    void fichierMalForme() throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("invalide.txt");
        Files.writeString(fichier, "1;Test;NORMALE\n");

        // Act et Assert
        assertThrows(
            IOException.class,
            () -> GestionFichier.charger(fichier)
        );
    }

    @Test
    @DisplayName("Refuser un identifiant non numerique")
    void identifiantInvalide() throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("invalide.txt");
        Files.writeString(fichier, "abc;Test;NORMALE;;false\n");

        // Act et Assert
        assertThrows(
            IOException.class,
            () -> GestionFichier.charger(fichier)
        );
    }

    @Test
    @DisplayName("Refuser une priorite inconnue")
    void prioriteInvalide() throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("invalide.txt");
        Files.writeString(fichier, "1;Test;URGENTE;;false\n");

        // Act et Assert
        assertThrows(
            IOException.class,
            () -> GestionFichier.charger(fichier)
        );
    }

    @ParameterizedTest(name = "échéance \"{0}\" refusée")
    @DisplayName("Refuser plusieurs échéances invalides au chargement")
    @CsvSource({
        "2026-02-30",
        "2026-13-01",
        "18/12/2026",
        "demain"
    })
    void echeancesInvalides(String echeance) throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("invalide.txt");
        Files.writeString(
            fichier, "1;Test;NORMALE;" + echeance + ";false\n"
        );

        // Act et Assert
        assertThrows(
            IOException.class,
            () -> GestionFichier.charger(fichier)
        );
    }

    @Test
    @DisplayName("Refuser une echeance invalide")
    void echeanceInvalide() throws IOException {
        // Arrange
        Path fichier = dossierTemporaire.resolve("invalide.txt");
        Files.writeString(
            fichier, "1;Test;NORMALE;2026-02-30;false\n"
        );

        // Act et Assert
        assertThrows(
            IOException.class,
            () -> GestionFichier.charger(fichier)
        );
    }

    @Test
    @DisplayName("Refuser une sauvegarde vers un dossier")
    void sauvegardeImpossible() {
        // Arrange
        Path fichier = dossierTemporaire;

        // Act et Assert
        assertThrows(
            IOException.class,
            () -> GestionFichier.sauvegarder(List.of(), fichier)
        );
    }
}
