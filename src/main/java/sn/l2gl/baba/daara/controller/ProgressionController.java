package sn.l2gl.baba.daara.controller;

import sn.l2gl.baba.daara.exception.DaaraException;
import sn.l2gl.baba.daara.model.dao.ProgressionDao;
import sn.l2gl.baba.daara.model.dao.TalibeDao;
import sn.l2gl.baba.daara.model.models.Progression;
import sn.l2gl.baba.daara.model.models.Talibe;
import sn.l2gl.baba.daara.util.CsvExporter;
import sn.l2gl.baba.daara.view.ProgressionView;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLEUR (MVC) des progressions : filtre par talibe, validation des saisies
 * (nombre de versets entier, date au format AAAA-MM-JJ), exceptions capturees ici.
 */
public class ProgressionController {

    private final ProgressionDao dao = new ProgressionDao();
    private final TalibeDao talibeDao = new TalibeDao(); // pour alimenter les combos de talibes
    private final ProgressionView vue;

    private Progression enCours;
    private List<Progression> affiches = new ArrayList<>();

    public ProgressionController(ProgressionView vue) {
        this.vue = vue;

        vue.getBoutonFiltrer().addActionListener(e -> filtrerParTalibe());
        vue.getBoutonTout().addActionListener(e -> rafraichir());
        vue.getBoutonNouveau().addActionListener(e -> reinitialiser());
        vue.getBoutonEnregistrer().addActionListener(e -> enregistrer());
        vue.getBoutonSupprimer().addActionListener(e -> supprimer());
        vue.getBoutonExporter().addActionListener(e -> exporter());
        vue.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) remplirDepuisSelection();
        });

        rafraichir();
    }

    /** Recharge la table ET les listes deroulantes de talibes depuis la base. */
    public void rafraichir() {
        vue.chargerTalibes(talibeDao.listerTous()); // combo alimentee depuis la base
        affiches = dao.listerTous();
        vue.afficher(affiches);
    }

    private void filtrerParTalibe() {
        Talibe talibe = (Talibe) vue.getComboFiltreTalibe().getSelectedItem();
        if (talibe == null) return;
        affiches = dao.listerParTalibe(talibe.getMatricule());
        vue.afficher(affiches);
    }

    private void remplirDepuisSelection() {
        Long id = vue.getIdSelectionne();
        if (id == null) return;
        dao.trouver(id).ifPresent(p -> {
            enCours = p;
            vue.remplir(p);
        });
    }

    private void enregistrer() {
        Talibe talibe = (Talibe) vue.getComboTalibe().getSelectedItem();
        String sourate = vue.getChampSourate().getText().trim();
        String texteVersets = vue.getChampNombreVersets().getText().trim();
        String texteDate = vue.getChampDateEvaluation().getText().trim();
        String appreciation = vue.getChampAppreciation().getText().trim();

        if (talibe == null) {
            JOptionPane.showMessageDialog(vue,
                    "Une progression doit etre rattachee a un talibe. Creez d'abord un talibe.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int nombreVersets;
        try {
            nombreVersets = Integer.parseInt(texteVersets);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vue, "Le nombre de versets doit etre un entier.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate dateEvaluation = null;
        if (!texteDate.isEmpty()) {
            try {
                dateEvaluation = LocalDate.parse(texteDate); // format attendu : AAAA-MM-JJ
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(vue, "Date invalide. Format attendu : AAAA-MM-JJ (ex : 2026-01-15).",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        try {
            if (enCours == null) {
                // id null : il sera auto-genere par la base a l'insertion
                dao.inserer(new Progression(null, talibe, sourate, nombreVersets,
                        dateEvaluation, appreciation));
            } else {
                enCours.setTalibe(talibe);
                enCours.setSourate(sourate);
                enCours.setNombreVersets(nombreVersets);
                enCours.setDateEvaluation(dateEvaluation);
                enCours.setAppreciation(appreciation);
                dao.modifier(enCours);
            }
            reinitialiser();
            rafraichir();
        } catch (DaaraException ex) {
            // ProgressionInvalideException (sourate vide, versets < 0...) capturee ici
            JOptionPane.showMessageDialog(vue, ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimer() {
        Long id = vue.getIdSelectionne();
        if (id == null) {
            JOptionPane.showMessageDialog(vue, "Selectionnez une progression a supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer la progression n\u00b0 " + id + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(id);
            reinitialiser();
            rafraichir();
        } catch (DaaraException ex) {
            JOptionPane.showMessageDialog(vue, ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Exporte la liste actuellement affichee (filtree ou complete) au format CSV. */
    private void exporter() {
        JFileChooser choix = new JFileChooser();
        choix.setSelectedFile(new File("progressions.csv"));
        if (choix.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) return;

        String[] entetes = {"id", "talibe", "sourate", "nombreVersets", "dateEvaluation", "appreciation"};
        List<String[]> lignes = new ArrayList<>();
        for (Progression p : affiches) {
            lignes.add(new String[]{
                    String.valueOf(p.getId()),
                    p.getTalibe().getPrenom() + " " + p.getTalibe().getNom(),
                    p.getSourate(),
                    String.valueOf(p.getNombreVersets()),
                    p.getDateEvaluation() == null ? "" : p.getDateEvaluation().toString(),
                    p.getAppreciation() == null ? "" : p.getAppreciation()});
        }
        try {
            CsvExporter.exporter(choix.getSelectedFile(), entetes, lignes);
            JOptionPane.showMessageDialog(vue, "Export termine : " + choix.getSelectedFile().getName(),
                    "Export CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(vue, "Echec de l'export : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reinitialiser() {
        enCours = null;
        vue.reinitialiser();
    }
}
