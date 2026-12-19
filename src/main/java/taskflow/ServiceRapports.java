package taskflow;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.util.List;

/**
 * Service de rapports simulé (B3).
 * Aucun appel réseau : l'envoi est seulement affiché et journalisé.
 * La clé complète n'est jamais affichée ni journalisée.
 */
public class ServiceRapports {

    private static final Logger logger =
            LoggerFactory.getLogger(ServiceRapports.class);

    static final String MASQUE = "****";
    static final int CARACTERES_VISIBLES = 4;

    private final String url;
    private final String cle;

    public ServiceRapports(String url, String cle) {
        this.url = url;
        this.cle = cle;
    }

    /**
     * Masque la clé : les quatre premiers caractères suivis de ****.
     * Clé absente, vide ou de moins de quatre caractères : **** seulement,
     * pour ne jamais révéler une clé courte en entier.
     */
    public static String masquerCle(String cle) {
        if (cle == null || cle.length() < CARACTERES_VISIBLES) {
            return MASQUE;
        }
        return cle.substring(0, CARACTERES_VISIBLES) + MASQUE;
    }

    /**
     * Construit le résumé, simule l'envoi et retourne les lignes à afficher.
     */
    public List<String> envoyerResume(GestionnaireTaches gestionnaire,
                                      LocalDate dateReference) {

        int aFaire = gestionnaire.nombreAFaire();
        int terminees = gestionnaire.nombreTerminees();
        int enRetard = gestionnaire.nombreEnRetard(dateReference);

        logger.info("Envoi simulé du résumé vers {} : {} à faire, {} terminée(s), {} en retard",
                url, aFaire, terminees, enRetard);

        return List.of(
                "À faire : " + aFaire,
                "Terminée : " + terminees,
                "En retard : " + enRetard,
                "",
                "Service de rapports : " + url,
                "Clé d'accès : " + masquerCle(cle),
                "Envoi simulé : aucun appel réseau effectué."
        );
    }
}
