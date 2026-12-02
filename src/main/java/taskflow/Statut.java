package taskflow;

/** Statut d'une tâche. Le texte d'affichage est identique à celui de la v1.0.0. */
public enum Statut {
    A_FAIRE("À faire"),
    TERMINEE("Terminée");

    private final String affichage;

    Statut(String affichage) {
        this.affichage = affichage;
    }

    @Override
    public String toString() {
        return affichage;
    }
}