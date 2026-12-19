package taskflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TacheTest {

    private Tache tache;

    @BeforeEach
    void initialiser() {
        tache = new Tache(1, "Réviser Java",
                Priorite.NORMALE, null, Statut.A_FAIRE);
    }

    @Test
    @DisplayName("Créer une tâche avec les bonnes valeurs")
    void creerTache() {
        // Arrange
        LocalDate date = LocalDate.of(2026, 12, 20);

        // Act
        Tache resultat = new Tache(2, "Projet",
                Priorite.ELEVEE, date, Statut.A_FAIRE);

        // Assert
        assertAll(
            () -> assertEquals(2, resultat.getId()),
            () -> assertEquals("Projet", resultat.getTitre()),
            () -> assertEquals(Priorite.ELEVEE,
                    resultat.getPriorite()),
            () -> assertEquals(date, resultat.getEcheance()),
            () -> assertFalse(resultat.isTerminee())
        );
    }

    @Test
    @DisplayName("Marquer une tâche comme terminée")
    void terminerTache() {
        tache.terminer();

        assertTrue(tache.isTerminee());
        assertEquals("Terminée", tache.getStatut());
    }

    @Test
    @DisplayName("Modifier la priorité d'une tâche")
    void modifierPriorite() {
        tache.setPriorite(Priorite.ELEVEE);

        assertEquals(Priorite.ELEVEE, tache.getPriorite());
    }

    @Test
    @DisplayName("Ajouter une échéance")
    void ajouterEcheance() {
        LocalDate date = LocalDate.of(2026, 12, 20);

        tache.setEcheance(date);

        assertEquals(date, tache.getEcheance());
    }

    @Test
    @DisplayName("Retirer une échéance")
    void retirerEcheance() {
        tache.setEcheance(LocalDate.now());

        tache.setEcheance(null);

        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Refuser un identifiant invalide")
    void identifiantInvalide() {
        assertThrows(IllegalArgumentException.class,
            () -> new Tache(0, "Projet",
                Priorite.NORMALE, null, Statut.A_FAIRE));
    }

    @Test
    @DisplayName("Refuser un titre vide")
    void titreVide() {
        assertThrows(IllegalArgumentException.class,
            () -> new Tache(1, " ",
                Priorite.NORMALE, null, Statut.A_FAIRE));
    }

    @Test
    @DisplayName("Refuser une modification vers une priorité nulle")
    void prioriteNulle() {
        assertThrows(IllegalArgumentException.class,
            () -> tache.setPriorite(null));
    }

    @Test
    @DisplayName("Une tâche dont l'échéance était hier est en retard")
    void retardHier() {
        // Arrange
        LocalDate reference = LocalDate.of(2026, 12, 17);
        tache.setEcheance(reference.minusDays(1));

        // Act
        boolean resultat = tache.estEnRetard(reference);

        // Assert
        assertTrue(resultat);
    }

    @Test
    @DisplayName("Une tâche prévue aujourd'hui n'est pas en retard")
    void echeanceAujourdhui() {
        // Arrange
        LocalDate reference = LocalDate.of(2026, 12, 17);
        tache.setEcheance(reference);

        // Act
        boolean resultat = tache.estEnRetard(reference);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une tâche prévue demain n'est pas en retard")
    void echeanceDemain() {
        // Arrange
        LocalDate reference = LocalDate.of(2026, 12, 17);
        tache.setEcheance(reference.plusDays(1));

        // Act
        boolean resultat = tache.estEnRetard(reference);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une tâche sans échéance n'est pas en retard")
    void sansEcheance() {
        // Arrange
        LocalDate reference = LocalDate.of(2026, 12, 17);
        tache.setEcheance(null);

        // Act
        boolean resultat = tache.estEnRetard(reference);

        // Assert
        assertFalse(resultat);
    }

    @Test
    @DisplayName("Une tâche terminée n'est pas en retard")
    void termineeSansRetard() {
        // Arrange
        LocalDate reference = LocalDate.of(2026, 12, 17);
        tache.setEcheance(reference.minusDays(1));
        tache.terminer();

        // Act
        boolean resultat = tache.estEnRetard(reference);

        // Assert
        assertFalse(resultat);
    }
@Test
@DisplayName("Refuser un statut nul")
void statutNul() {
    assertThrows(IllegalArgumentException.class,
        () -> new Tache(1, "Projet",
            Priorite.NORMALE, null, null));
}
}
