package taskflow;

import org.apache.poi.ss.usermodel.*;
import org.junit.jupiter.api.*;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue 23 — Validation de l'export Excel V2 (branche test/V2-export-excel).
 * Responsable : Karim Touré.
 *
 * Chaque test exporte des tâches FICTIVES avec ExportExcel.exporter(...),
 * relit le .xlsx avec Apache POI et vérifie les cellules.
 * Preuves conservées dans target/preuves-issue23/ :
 *   - les fichiers .xlsx produits ;
 *   - journal_tests.txt (contenu relu de chaque fichier, cellule par cellule).
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Issue 23 – Validation de l'export Excel V2")
class ExportExcelValidationTest {

    // Colonnes définies par US-E1 : ID | Titre | Priorité | Échéance | Statut
    static final int COL_ID = 0;
    static final int COL_TITRE = 1;
    static final int COL_PRIORITE = 2;
    static final int COL_ECHEANCE = 3;
    static final int COL_STATUT = 4;

    static final Path PREUVES = Path.of("target", "preuves-issue23");
    static final Path JOURNAL = PREUVES.resolve("journal_tests.txt");

    private static final DataFormatter FORMAT = new DataFormatter();

    // ------------------------------------------------------------------
    // Données fictives
    // ------------------------------------------------------------------

    private static List<Tache> jeuDeQuatreTaches() {
        return List.of(
                new Tache(1, "Préparer la démo du sprint", Priorite.ELEVEE, LocalDate.of(2026, 12, 10), Statut.A_FAIRE),
                new Tache(2, "Réviser l'intra INF1763", Priorite.NORMALE, null, Statut.A_FAIRE),
                new Tache(3, "Corriger le bogue #17", Priorite.BASSE, LocalDate.of(2026, 11, 28), Statut.TERMINEE),
                new Tache(4, "Rédiger le README", Priorite.NORMALE, LocalDate.of(2026, 12, 15), Statut.A_FAIRE));
    }

    @BeforeAll
    static void preparer() throws Exception {
        Files.createDirectories(PREUVES);
        Files.writeString(JOURNAL,
                "=== Issue 23 – Journal de validation de l'export Excel ===\n"
                        + "Exécuté le : " + LocalDateTime.now().withNano(0) + "\n"
                        + "Java : " + System.getProperty("java.version")
                        + " | OS : " + System.getProperty("os.name") + "\n\n",
                StandardCharsets.UTF_8);
    }

    // ------------------------------------------------------------------
    // S1 – Une ou plusieurs tâches
    // ------------------------------------------------------------------

    @Test @Order(1)
    @DisplayName("S1a – Une seule tâche : la ligne est correcte")
    void uneSeuleTache() throws Exception {
        Tache t = new Tache(1, "Planifier la rétrospective", Priorite.NORMALE, LocalDate.of(2026, 12, 10), Statut.A_FAIRE);
        Path f = PREUVES.resolve("S1a_une_tache.xlsx");

        assertEquals(1, ExportExcel.exporter(List.of(t), f), "Valeur retournée = nombre de tâches");

        try (Workbook wb = ouvrir(f)) {
            Sheet s = wb.getSheetAt(0);
            journaliser("S1a – Une seule tâche", f, s);
            verifierEnTete(s);
            assertEquals(1, s.getLastRowNum(), "En-tête + 1 ligne de données");
            verifierLigne(s, 1, t);
        }
    }

    @Test @Order(2)
    @DisplayName("S1b – Plusieurs tâches : toutes les lignes, dans l'ordre, valeurs identiques")
    void plusieursTaches() throws Exception {
        List<Tache> taches = jeuDeQuatreTaches();
        Path f = PREUVES.resolve("S1b_plusieurs_taches.xlsx");

        assertEquals(4, ExportExcel.exporter(taches, f));

        try (Workbook wb = ouvrir(f)) {
            Sheet s = wb.getSheetAt(0);
            journaliser("S1b – Plusieurs tâches", f, s);
            assertEquals(1, wb.getNumberOfSheets(), "Une seule feuille");
            assertEquals("Tâches", s.getSheetName(), "Nom de la feuille (US-E1)");
            verifierEnTete(s);
            assertEquals(4, s.getLastRowNum(), "En-tête + 4 lignes de données");
            for (int i = 0; i < taches.size(); i++) {
                verifierLigne(s, i + 1, taches.get(i));
            }
        }
    }

    // ------------------------------------------------------------------
    // S2 – Liste vide (US-E4 : fichier créé avec seulement l'en-tête)
    // ------------------------------------------------------------------

    @Test @Order(3)
    @DisplayName("S2 – Liste vide : fichier créé, en-tête seulement, 0 tâche")
    void listeVide() throws Exception {
        Path f = PREUVES.resolve("S2_liste_vide.xlsx");
        Files.deleteIfExists(f);

        assertEquals(0, ExportExcel.exporter(List.of(), f), "0 tâche exportée");
        assertTrue(Files.exists(f), "Le classeur doit être créé (US-E4)");

        try (Workbook wb = ouvrir(f)) {
            Sheet s = wb.getSheetAt(0);
            journaliser("S2 – Liste vide", f, s);
            verifierEnTete(s);
            assertEquals(0, s.getLastRowNum(), "Seule la ligne d'en-tête est attendue");
        }
    }

    // ------------------------------------------------------------------
    // S3 – Titres accentués
    // ------------------------------------------------------------------

    @Test @Order(4)
    @DisplayName("S3 – Titres accentués : caractères identiques")
    void titresAccentues() throws Exception {
        List<Tache> taches = List.of(
                new Tache(1, "Réviser l'été — àâäçéèêëîïôöûùüÿ", Priorite.ELEVEE, null, Statut.A_FAIRE),
                new Tache(2, "ÉLÈVE À L'ÉCOLE : ÇA MARCHE Ô ŒUVRE", Priorite.NORMALE, null, Statut.TERMINEE),
                new Tache(3, "Tâche n° 3 « naïveté » et cœur", Priorite.BASSE, null, Statut.A_FAIRE));
        Path f = PREUVES.resolve("S3_titres_accentues.xlsx");

        ExportExcel.exporter(taches, f);

        try (Workbook wb = ouvrir(f)) {
            Sheet s = wb.getSheetAt(0);
            journaliser("S3 – Titres accentués", f, s);
            for (int i = 0; i < taches.size(); i++) {
                assertEquals(taches.get(i).getTitre(), texte(s, i + 1, COL_TITRE),
                        "Titre accentué ligne " + (i + 1));
            }
            // Les accents des autres colonnes doivent aussi être corrects
            assertEquals("Élevée", texte(s, 1, COL_PRIORITE));
            assertEquals("Terminée", texte(s, 2, COL_STATUT));
            assertEquals("À faire", texte(s, 1, COL_STATUT));
            assertEquals("Échéance", texte(s, 0, COL_ECHEANCE));
        }
    }

    // ------------------------------------------------------------------
    // S4 – Avec / sans échéance
    // ------------------------------------------------------------------

    @Test @Order(5)
    @DisplayName("S4 – Avec échéance : vraie date Excel correcte / sans échéance : cellule vide")
    void echeances() throws Exception {
        List<Tache> taches = List.of(
                new Tache(1, "Remettre le mini-projet 2", Priorite.ELEVEE, LocalDate.of(2026, 12, 12), Statut.A_FAIRE),
                new Tache(2, "Lire la documentation Maven", Priorite.NORMALE, null, Statut.A_FAIRE),
                new Tache(3, "Tâche du 29 février", Priorite.BASSE, LocalDate.of(2028, 2, 29), Statut.A_FAIRE));
        Path f = PREUVES.resolve("S4_echeances.xlsx");

        ExportExcel.exporter(taches, f);

        try (Workbook wb = ouvrir(f)) {
            Sheet s = wb.getSheetAt(0);
            journaliser("S4 – Avec / sans échéance", f, s);

            Cell avec = s.getRow(1).getCell(COL_ECHEANCE);
            assertEquals(CellType.NUMERIC, avec.getCellType(), "Échéance stockée comme vraie date Excel");
            assertTrue(DateUtil.isCellDateFormatted(avec), "Cellule formatée comme date");
            assertEquals(LocalDate.of(2026, 12, 12), avec.getLocalDateTimeCellValue().toLocalDate());
            assertEquals("2026-12-12", texte(s, 1, COL_ECHEANCE), "Affichage AAAA-MM-JJ, comme la commande de liste");

            Cell sans = s.getRow(2).getCell(COL_ECHEANCE);
            assertTrue(sans == null || sans.getCellType() == CellType.BLANK, "Sans échéance : cellule vide (US-E1)");

            assertEquals("2028-02-29", texte(s, 3, COL_ECHEANCE), "Année bissextile");
        }
    }

    // ------------------------------------------------------------------
    // S5 – Tâche terminée
    // ------------------------------------------------------------------

    @Test @Order(6)
    @DisplayName("S5 – Tâche terminée : statut correct")
    void statutTermine() throws Exception {
        Tache t = new Tache(5, "Configurer le fat-jar", Priorite.NORMALE, null, Statut.A_FAIRE);
        t.terminer(); // passage À faire -> Terminée par la méthode métier
        List<Tache> taches = List.of(
                new Tache(1, "Préparer la démo du sprint", Priorite.ELEVEE, null, Statut.A_FAIRE),
                new Tache(3, "Corriger le bogue #17", Priorite.BASSE, null, Statut.TERMINEE),
                t);
        Path f = PREUVES.resolve("S5_statut.xlsx");

        ExportExcel.exporter(taches, f);

        try (Workbook wb = ouvrir(f)) {
            Sheet s = wb.getSheetAt(0);
            journaliser("S5 – Statut", f, s);
            assertEquals("À faire", texte(s, 1, COL_STATUT));
            assertEquals("Terminée", texte(s, 2, COL_STATUT));
            assertEquals("Terminée", texte(s, 3, COL_STATUT), "Tâche terminée via terminer()");
        }
    }

    // ------------------------------------------------------------------
    // S6 – Chemin invalide (US-E3)
    // ------------------------------------------------------------------

    @Test @Order(7)
    @DisplayName("S6a – Dossier inexistant : NoSuchFileException, aucun fichier créé")
    void dossierInexistant() throws Exception {
        Path f = PREUVES.resolve("dossier_qui_n_existe_pas").resolve("export.xlsx");

        NoSuchFileException e = assertThrows(NoSuchFileException.class,
                () -> ExportExcel.exporter(jeuDeQuatreTaches(), f));

        ecrire("--- S6a – Dossier inexistant ---\nChemin : " + f.toAbsolutePath()
                + "\nException : " + e.getClass().getSimpleName() + " : " + e.getMessage()
                + "\nFichier créé ? " + Files.exists(f) + "\n\n");
        assertFalse(Files.exists(f), "Aucun fichier ne doit être créé");
        assertFalse(Files.exists(f.getParent()), "Le dossier ne doit pas être créé (seulement pour le fichier par défaut)");
    }

    @Test @Order(8)
    @DisplayName("S6b – Le « dossier » est un fichier : erreur, aucun fichier créé")
    void parentEstUnFichier() throws Exception {
        Path faux = PREUVES.resolve("je_suis_un_fichier.txt");
        Files.writeString(faux, "fichier ordinaire");
        Path f = faux.resolve("export.xlsx");

        NoSuchFileException e = assertThrows(NoSuchFileException.class,
                () -> ExportExcel.exporter(jeuDeQuatreTaches(), f));

        ecrire("--- S6b – Parent qui est un fichier ---\nChemin : " + f.toAbsolutePath()
                + "\nException : " + e.getClass().getSimpleName() + " : " + e.getMessage() + "\n\n");
        assertFalse(Files.isDirectory(faux));
    }

    // ------------------------------------------------------------------
    // S7 – Nom personnalisé (US-E2)
    // ------------------------------------------------------------------

    @Test @Order(9)
    @DisplayName("S7a – Calcul du chemin : défaut, extension ajoutée, extension conservée")
    void calculDuChemin() throws Exception {
        assertEquals(ExportExcel.FICHIER_PAR_DEFAUT, ExportExcel.cheminDepuisSaisie(""));
        assertEquals(ExportExcel.FICHIER_PAR_DEFAUT, ExportExcel.cheminDepuisSaisie("   "));
        assertEquals(Path.of("rapport.xlsx"), ExportExcel.cheminDepuisSaisie("rapport"));
        assertEquals(Path.of("rapport.xlsx"), ExportExcel.cheminDepuisSaisie("  rapport.xlsx  "));
        assertEquals(Path.of("Rapport.XLSX"), ExportExcel.cheminDepuisSaisie("Rapport.XLSX"));
        ecrire("--- S7a – Calcul du chemin ---\n"
                + "''               -> " + ExportExcel.cheminDepuisSaisie("") + "\n"
                + "'rapport'        -> " + ExportExcel.cheminDepuisSaisie("rapport") + "\n"
                + "'Rapport.XLSX'   -> " + ExportExcel.cheminDepuisSaisie("Rapport.XLSX") + "\n\n");
    }

    @Test @Order(10)
    @DisplayName("S7b – Nom personnalisé avec espaces et accents : fichier créé")
    void nomPersonnalise() throws Exception {
        String saisie = "target/preuves-issue23/Rapport Équipe10 décembre";   // sans .xlsx, comme un utilisateur
        Path f = ExportExcel.cheminDepuisSaisie(saisie);
        Files.deleteIfExists(f);

        ExportExcel.exporter(jeuDeQuatreTaches(), f);

        assertEquals("Rapport Équipe10 décembre.xlsx", f.getFileName().toString());
        assertTrue(Files.exists(f), "Le fichier au nom personnalisé doit exister");
        assertTrue(Files.size(f) > 0);
        try (Workbook wb = ouvrir(f)) {
            Sheet s = wb.getSheetAt(0);
            journaliser("S7b – Nom personnalisé", f, s);
            assertEquals(4, s.getLastRowNum());
        }
    }

    // ==================================================================
    // Utilitaires
    // ==================================================================

    private static Workbook ouvrir(Path f) throws Exception {
        assertTrue(Files.exists(f), "Fichier introuvable : " + f.toAbsolutePath());
        try (InputStream in = Files.newInputStream(f)) {
            return WorkbookFactory.create(in);   // échoue si ce n'est pas un vrai .xlsx
        }
    }

    private static void verifierEnTete(Sheet s) {
        String[] attendus = { "ID", "Titre", "Priorité", "Échéance", "Statut" };
        for (int c = 0; c < attendus.length; c++) {
            assertEquals(attendus[c], texte(s, 0, c), "En-tête colonne " + (c + 1));
        }
    }

    /** Vérifie qu'une ligne contient exactement les valeurs affichées par la commande de liste. */
    private static void verifierLigne(Sheet s, int ligne, Tache t) {
        assertEquals(String.valueOf(t.getId()), texte(s, ligne, COL_ID), "ID ligne " + ligne);
        assertEquals(t.getTitre(), texte(s, ligne, COL_TITRE), "Titre ligne " + ligne);
        assertEquals(t.getPriorite().toString(), texte(s, ligne, COL_PRIORITE), "Priorité ligne " + ligne);
        String date = t.getEcheance() == null ? "" : t.getEcheance().toString();
        assertEquals(date, texte(s, ligne, COL_ECHEANCE), "Échéance ligne " + ligne);
        assertEquals(t.getStatut(), texte(s, ligne, COL_STATUT), "Statut ligne " + ligne);
    }

    private static String texte(Sheet s, int ligne, int col) {
        Row r = s.getRow(ligne);
        if (r == null) return "";
        Cell c = r.getCell(col);
        return c == null ? "" : FORMAT.formatCellValue(c).trim();
    }

    /** Écrit dans le journal de preuves le contenu relu du fichier, cellule par cellule. */
    private static void journaliser(String scenario, Path f, Sheet s) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("--- ").append(scenario).append(" ---\n")
          .append("Fichier : ").append(f.toAbsolutePath()).append(" (").append(Files.size(f)).append(" octets)\n")
          .append("Feuille : ").append(s.getSheetName()).append("\n");
        for (int i = 0; i <= s.getLastRowNum(); i++) {
            Row r = s.getRow(i);
            sb.append(String.format("L%-2d | ", i + 1));
            if (r != null) {
                for (int j = 0; j < Math.max(r.getLastCellNum(), 0); j++) {
                    Cell c = r.getCell(j);
                    String type = (c == null) ? "VIDE" : c.getCellType().toString();
                    sb.append(c == null ? "" : FORMAT.formatCellValue(c)).append(" [").append(type).append("] | ");
                }
            }
            sb.append('\n');
        }
        sb.append('\n');
        ecrire(sb.toString());
        System.out.print(sb);
    }

    private static void ecrire(String texte) throws Exception {
        Files.writeString(JOURNAL, texte, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
    }
}
