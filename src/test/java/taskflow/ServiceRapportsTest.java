package taskflow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiceRapportsTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 18);
    private static final String URL = "https://rapports-test.example.com/rapports";
    private static final String CLE = "abcd1234secret";

    private GestionnaireTaches gestionnaire;
    private ServiceRapports service;

    @BeforeEach
    void initialiser() {
        gestionnaire = new GestionnaireTaches();
        service = new ServiceRapports(URL, CLE);
    }

    @Test
    @DisplayName("Résumé d'une liste vide : tous les compteurs à zéro")
    void resumeListeVide() {
        // Arrange : liste vide
        // Act
        List<String> lignes = service.envoyerResume(gestionnaire, AUJOURDHUI);
        // Assert
        assertAll(
            () -> assertTrue(lignes.contains("À faire : 0")),
            () -> assertTrue(lignes.contains("Terminée : 0")),
            () -> assertTrue(lignes.contains("En retard : 0"))
        );
    }

    @Test
    @DisplayName("Résumé d'une liste mixte : compte par statut et retards")
    void resumeListeMixte() {
        // Arrange
        gestionnaire.ajouterTache("En retard", Priorite.ELEVEE, AUJOURDHUI.minusDays(1));
        gestionnaire.ajouterTache("Aujourd'hui", Priorite.NORMALE, AUJOURDHUI);
        gestionnaire.ajouterTache("Sans échéance", Priorite.BASSE, null);
        Tache finie = gestionnaire.ajouterTache("Finie", Priorite.NORMALE, AUJOURDHUI.plusDays(1));
        gestionnaire.terminerTache(finie.getId());
        // Act
        List<String> lignes = service.envoyerResume(gestionnaire, AUJOURDHUI);
        // Assert
        assertAll(
            () -> assertTrue(lignes.contains("À faire : 3")),
            () -> assertTrue(lignes.contains("Terminée : 1")),
            () -> assertTrue(lignes.contains("En retard : 1"))
        );
    }

    @Test
    @DisplayName("Une tâche terminée dont l'échéance est passée n'est pas en retard")
    void termineeEchueNonEnRetard() {
        // Arrange
        Tache tache = gestionnaire.ajouterTache("Vieille", Priorite.NORMALE, AUJOURDHUI.minusDays(10));
        gestionnaire.terminerTache(tache.getId());
        // Act
        int enRetard = gestionnaire.nombreEnRetard(AUJOURDHUI);
        // Assert
        assertEquals(0, enRetard);
    }

    @Test
    @DisplayName("Le résumé affiche l'URL et la clé masquée, jamais la clé complète")
    void cleJamaisEnEntier() {
        // Act
        List<String> lignes = service.envoyerResume(gestionnaire, AUJOURDHUI);
        // Assert
        assertAll(
            () -> assertTrue(lignes.contains("Service de rapports : " + URL)),
            () -> assertTrue(lignes.contains("Clé d'accès : abcd****")),
            () -> assertTrue(lignes.stream().noneMatch(l -> l.contains(CLE)))
        );
    }

    @ParameterizedTest(name = "clé \"{0}\" → \"{1}\"")
    @DisplayName("Masquage de la clé selon sa longueur")
    @CsvSource({
        "abcd1234, abcd****",
        "abcde,    abcd****",
        "abcd,     ****",
        "abc,      ****",
        "a,        ****",
        "'',       ****"
    })
    void masquerCle(String cle, String attendu) {
        assertEquals(attendu, ServiceRapports.masquerCle(cle));
    }

    @Test
    @DisplayName("Une clé absente est masquée sans erreur")
    void masquerCleAbsente() {
        assertEquals("****", ServiceRapports.masquerCle(null));
    }
}
