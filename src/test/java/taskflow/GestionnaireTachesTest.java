package taskflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class GestionnaireTachesTest {

    private GestionnaireTaches gestionnaire;

    @BeforeEach
    void initialiser() {
        gestionnaire = new GestionnaireTaches();
    }

    @Test
    @DisplayName("Un nouveau gestionnaire est vide")
    void listeVide() {
        assertTrue(gestionnaire.estVide());
        assertEquals(0, gestionnaire.nombreTaches());
    }

    @Test
    @DisplayName("Ajouter une tâche au gestionnaire")
    void ajouterTache() {
        Tache tache = gestionnaire.ajouterTache(
                "Projet", Priorite.NORMALE, null);

        assertAll(
            () -> assertEquals(1, tache.getId()),
            () -> assertEquals(1, gestionnaire.nombreTaches()),
            () -> assertFalse(gestionnaire.estVide()),
            () -> assertFalse(tache.isTerminee())
        );
    }

    @Test
    @DisplayName("Attribuer des identifiants distincts")
    void identifiantsDistincts() {
        Tache premiere = gestionnaire.ajouterTache(
                "Projet 1", Priorite.NORMALE, null);
        Tache seconde = gestionnaire.ajouterTache(
                "Projet 2", Priorite.BASSE, null);

        assertEquals(1, premiere.getId());
        assertEquals(2, seconde.getId());
    }

    @Test
    @DisplayName("Retrouver une tâche existante")
    void trouverTache() {
        Tache tache = gestionnaire.ajouterTache(
                "Projet", Priorite.NORMALE, null);

        Tache resultat = gestionnaire.trouverTache(tache.getId());

        assertSame(tache, resultat);
    }

    @Test
    @DisplayName("Un identifiant inconnu ne retourne aucune tâche")
    void identifiantInconnu() {
        Tache resultat = gestionnaire.trouverTache(999);

        assertNull(resultat);
    }

    @Test
    @DisplayName("Terminer une tâche existante")
    void terminerTache() {
        Tache tache = gestionnaire.ajouterTache(
                "Projet", Priorite.NORMALE, null);

        boolean resultat = gestionnaire.terminerTache(tache.getId());

        assertTrue(resultat);
        assertTrue(tache.isTerminee());
    }

    @Test
    @DisplayName("Modifier la priorité d'une tâche existante")
    void modifierPriorite() {
        Tache tache = gestionnaire.ajouterTache(
                "Projet", Priorite.NORMALE, null);

        boolean resultat = gestionnaire.modifierPriorite(
                tache.getId(), Priorite.ELEVEE);

        assertTrue(resultat);
        assertEquals(Priorite.ELEVEE, tache.getPriorite());
    }

    @Test
    @DisplayName("Modifier l'échéance d'une tâche existante")
    void modifierEcheance() {
        Tache tache = gestionnaire.ajouterTache(
                "Projet", Priorite.NORMALE, null);
        LocalDate date = LocalDate.of(2026, 12, 20);

        boolean resultat = gestionnaire.modifierEcheance(
                tache.getId(), date);

        assertTrue(resultat);
        assertEquals(date, tache.getEcheance());
    }

    @Test
    @DisplayName("Retirer l'échéance d'une tâche existante")
    void retirerEcheance() {
        Tache tache = gestionnaire.ajouterTache(
                "Projet", Priorite.NORMALE, LocalDate.now());

        boolean resultat = gestionnaire.retirerEcheance(tache.getId());

        assertTrue(resultat);
        assertNull(tache.getEcheance());
    }

    @Test
    @DisplayName("Refuser les modifications sur une tâche inconnue")
    void modificationsTacheInconnue() {
        assertAll(
            () -> assertFalse(gestionnaire.terminerTache(999)),
            () -> assertFalse(gestionnaire.modifierPriorite(
                    999, Priorite.ELEVEE)),
            () -> assertFalse(gestionnaire.modifierEcheance(
                    999, LocalDate.now())),
            () -> assertFalse(gestionnaire.retirerEcheance(999))
        );
    }
}
