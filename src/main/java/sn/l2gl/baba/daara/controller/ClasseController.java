package sn.l2gl.baba.daara.controller;

import sn.l2gl.baba.daara.exception.DaaraException;
import sn.l2gl.baba.daara.model.dao.ClasseDao;
import sn.l2gl.baba.daara.model.dao.MaitreDao;
import sn.l2gl.baba.daara.model.models.Classe;
import sn.l2gl.baba.daara.model.models.Maitre;
import sn.l2gl.baba.daara.model.models.Niveau;
import sn.l2gl.baba.daara.util.CsvExporter;
import sn.l2gl.baba.daara.view.ClasseView;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLEUR (MVC) des classes : alimente la liste deroulante des maitres depuis
 * la base, valide les saisies, appelle le DAO et capture les exceptions metier.
 */
public class ClasseController {

    private final ClasseDao dao = new ClasseDao();
    private final MaitreDao maitreDao = new MaitreDao(); // pour alimenter la combo des maitres
    private final ClasseView vue;

    private Classe enCours;
    private List<Classe> affiches = new ArrayList<>();

    public ClasseController(ClasseView vue) {
        this.vue = vue;

        vue.getBoutonChercher().addActionListener(e -> rechercher());
        vue.getBoutonTout().addActionListener(e -> { vue.getChampRecherche().setText(""); rafraichir(); });
        vue.getBoutonNouveau().addActionListener(e -> reinitialiser());
        vue.getBoutonEnregistrer().addActionListener(e -> enregistrer());
        vue.getBoutonSupprimer().addActionListener(e -> supprimer());
        vue.getBoutonExporter().addActionListener(e -> exporter());
        vue.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) remplirDepuisSelection();
        });

        rafraichir();
    }

    /** Recharge la table ET la liste deroulante des maitres depuis la base. */
    public void rafraichir() {
        vue.chargerMaitres(maitreDao.listerTous()); // combo alimentee depuis la base, jamais saisie libre
        affiches = dao.listerTous();
        vue.afficher(affiches);
    }

    private void rechercher() {
        String texte = vue.getChampRecherche().getText().trim();
        affiches = texte.isEmpty() ? dao.listerTous() : dao.rechercherParLibelle(texte);
        vue.afficher(affiches);
    }

    private void remplirDepuisSelection() {
        String code = vue.getCodeSelectionne();
        if (code == null) return;
        dao.trouver(code).ifPresent(c -> {
            enCours = c;
            vue.remplir(c);
        });
    }

    private void enregistrer() {
        String code = vue.getChampCode().getText().trim();
        String libelle = vue.getChampLibelle().getText().trim();
        Niveau niveau = (Niveau) vue.getComboNiveau().getSelectedItem();
        Maitre maitre = (Maitre) vue.getComboMaitre().getSelectedItem();

        if (code.isEmpty() || libelle.isEmpty()) {
            JOptionPane.showMessageDialog(vue, "Le code et le libelle sont obligatoires.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (maitre == null) {
            JOptionPane.showMessageDialog(vue,
                    "Une classe doit obligatoirement avoir un maitre. Creez d'abord un maitre.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (enCours == null) {
                dao.inserer(new Classe(code, libelle, niveau, maitre));
            } else {
                enCours.setLibelle(libelle);
                enCours.setNiveau(niveau);
                enCours.setMaitre(maitre);
                dao.modifier(enCours);
            }
            reinitialiser();
            rafraichir();
        } catch (DaaraException ex) {
            JOptionPane.showMessageDialog(vue, ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimer() {
        String code = vue.getCodeSelectionne();
        if (code == null) {
            JOptionPane.showMessageDialog(vue, "Selectionnez une classe a supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer la classe \u00ab " + code + " \u00bb ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(code);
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
        choix.setSelectedFile(new File("classes.csv"));
        if (choix.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) return;

        String[] entetes = {"code", "libelle", "niveau", "maitre"};
        List<String[]> lignes = new ArrayList<>();
        for (Classe c : affiches) {
            lignes.add(new String[]{
                    c.getCode(), c.getLibelle(),
                    c.getNiveau() == null ? "" : c.getNiveau().name(),
                    c.getMaitre().getNomComplet()});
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
