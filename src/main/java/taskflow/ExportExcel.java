package taskflow;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 * C3 : export de la liste des tâches dans un classeur Excel (.xlsx).
 * Cette classe ne fait aucun affichage : les messages restent dans ConsoleUI.
 */
public final class ExportExcel {

    /** Fichier utilisé quand l'utilisateur appuie sur Entrée (US-E2). */
    public static final Path FICHIER_PAR_DEFAUT = Path.of("exports", "taches.xlsx");

    static final String NOM_FEUILLE = "Tâches";

    static final String[] EN_TETES = { "ID", "Titre", "Priorité", "Échéance", "Statut" };

    private static final String EXTENSION = ".xlsx";

    private ExportExcel() {
    }

    /**
     * Calcule le chemin du fichier à partir de la saisie de l'utilisateur (US-E2) :
     * saisie vide → fichier par défaut ; extension .xlsx ajoutée si absente.
     */
    public static Path cheminDepuisSaisie(String saisie) {
        return cheminDepuisSaisie(saisie, FICHIER_PAR_DEFAUT);
    }

    public static Path cheminDepuisSaisie(
            String saisie, Path fichierParDefaut) {

        if (saisie == null || saisie.trim().isEmpty()) {
            return fichierParDefaut;
        }

        String nom = saisie.trim();

        if (!nom.toLowerCase().endsWith(EXTENSION)) {
            nom = nom + EXTENSION;
        }

        return Path.of(nom);
    }

    /**
     * Écrit les tâches dans le fichier .xlsx indiqué.
     * Le dossier n'est créé automatiquement que pour le fichier par défaut (US-E2).
     *
     * @return le nombre de tâches exportées
     * @throws NoSuchFileException si le dossier visé n'existe pas
     * @throws IOException si le fichier ne peut pas être écrit (par exemple ouvert dans Excel)
     */
    public static int exporter(List<Tache> taches, Path fichier)
            throws IOException {
        return exporter(taches, fichier, FICHIER_PAR_DEFAUT);
    }

    public static int exporter(
            List<Tache> taches,
            Path fichier,
            Path fichierParDefaut
    ) throws IOException {

        Path dossier = fichier.toAbsolutePath().getParent();

        if (fichier.equals(fichierParDefaut)) {
            Files.createDirectories(dossier);
        } else if (dossier != null && !Files.isDirectory(dossier)) {
            throw new NoSuchFileException(dossier.toString());
        }

        // Le classeur est d'abord produit en mémoire : un fichier existant
        // n'est remplacé que si le classeur a été généré entièrement.
        byte[] contenu = genererClasseur(taches);

        Files.write(fichier, contenu);

        return taches.size();
    }

    static byte[] genererClasseur(List<Tache> taches) throws IOException {

        try (Workbook classeur = new XSSFWorkbook();
             ByteArrayOutputStream sortie = new ByteArrayOutputStream()) {

            Sheet feuille = classeur.createSheet(NOM_FEUILLE);

            ecrireEnTete(classeur, feuille);

            CellStyle styleDate = classeur.createCellStyle();
            styleDate.setDataFormat(
                    classeur.getCreationHelper()
                            .createDataFormat()
                            .getFormat("yyyy-mm-dd")   // même format que la commande de liste
            );

            int numeroLigne = 1;

            for (Tache tache : taches) {
                ecrireTache(feuille.createRow(numeroLigne), tache, styleDate);
                numeroLigne++;
            }

            for (int colonne = 0; colonne < EN_TETES.length; colonne++) {
                feuille.autoSizeColumn(colonne);
            }

            feuille.createFreezePane(0, 1);

            classeur.write(sortie);

            return sortie.toByteArray();
        }
    }

    private static void ecrireEnTete(Workbook classeur, Sheet feuille) {

        Font gras = classeur.createFont();
        gras.setBold(true);

        CellStyle styleEnTete = classeur.createCellStyle();
        styleEnTete.setFont(gras);

        Row ligne = feuille.createRow(0);

        for (int colonne = 0; colonne < EN_TETES.length; colonne++) {
            Cell cellule = ligne.createCell(colonne);
            cellule.setCellValue(EN_TETES[colonne]);
            cellule.setCellStyle(styleEnTete);
        }
    }

    private static void ecrireTache(Row ligne, Tache tache, CellStyle styleDate) {

        ligne.createCell(0).setCellValue(tache.getId());
        ligne.createCell(1).setCellValue(tache.getTitre());
        ligne.createCell(2).setCellValue(tache.getPriorite().toString());

        Cell echeance = ligne.createCell(3);   // cellule vide si aucune échéance
        if (tache.getEcheance() != null) {
            echeance.setCellValue(tache.getEcheance());
            echeance.setCellStyle(styleDate);
        }

        ligne.createCell(4).setCellValue(tache.getStatut());
    }
}