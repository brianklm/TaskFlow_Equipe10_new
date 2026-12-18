package taskflow;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class PrioriteTest {

    @ParameterizedTest
    @CsvSource({
        "Basse, BASSE",
        "Normale, NORMALE",
        "Élevée, ELEVEE",
        "elevee, ELEVEE",
        "BASSE, BASSE"
    })
    @DisplayName("Convertir correctement un texte en priorité")
    void convertirPriorite(String texte, Priorite attendue) {
        Priorite resultat = Priorite.depuisTexte(texte);

        assertEquals(attendue, resultat);
    }

    @Test
    @DisplayName("Utiliser la priorité normale par défaut")
    void prioriteParDefaut() {
        assertEquals(Priorite.NORMALE, Priorite.depuisTexte(""));
        assertEquals(Priorite.NORMALE, Priorite.depuisTexte(null));
    }

    @Test
    @DisplayName("Refuser une priorité inconnue")
    void prioriteInvalide() {
        assertThrows(IllegalArgumentException.class,
            () -> Priorite.depuisTexte("Urgente"));
    }
}
