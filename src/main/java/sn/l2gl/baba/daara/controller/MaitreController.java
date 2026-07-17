package sn.l2gl.baba.daara.controller;

import sn.l2gl.baba.daara.exception.DaaraException;
import sn.l2gl.baba.daara.model.dao.MaitreDao;
import sn.l2gl.baba.daara.model.models.Maitre;
import sn.l2gl.baba.daara.util.CsvExporter;
import sn.l2gl.baba.daara.view.MaitreView;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLEUR (MVC) des maitres : recoit les evenements de la vue,
 * agit sur le modele (MaitreDao), puis ordonne le rafraichissement de la vue.
 * Les exceptions metier levees par le DAO sont capturees ICI (JOptionPane).
 */
public class MaitreController {

    private final MaitreDao dao = new MaitreDao(); // le modele (acces donnees)
    private final MaitreView vue;

    // Maitre en cours d'edition (null = creation)
    private Maitre enCours;

    // Liste actuellement affichee dans la table (utilisee par l'export CSV)
    private List<Maitre> affiches = new ArrayList<>();

    public MaitreController(MaitreView vue) {
        this.vue = vue;

        // Branchement des ecouteurs : la vue n'a aucune logique metier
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

    /** Recharge la table depuis la base. */
    public void rafraichir() {
        affiches = dao.listerTous();
        vue.afficher(affiches);
    }

    private void rechercher() {
        String texte = vue.getChampRecherche().getText().trim();
        affiches = texte.isEmpty() ? dao.listerTous() : dao.rechercherParNom(texte);
        vue.afficher(affiches);
    }

    private void remplirDepuisSelection() {
        String matricule = vue.getMatriculeSelectionne();
        if (matricule == null) return;
        dao.trouver(matricule).ifPresent(m -> {
            enCours = m;
            vue.remplir(m);
        });
    }

    private void enregistrer() {
        String matricule = vue.getChampMatricule().getText().trim();
        String nomComplet = vue.getChampNomComplet().getText().trim();
        String telephone = vue.getChampTelephone().getText().trim();

        if (matricule.isEmpty() || nomComplet.isEmpty()) {
            JOptionPane.showMessageDialog(vue, "Le matricule et le nom complet sont obligatoires.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (enCours == null) {
                dao.inserer(new Maitre(matricule, nomComplet, telephone));
            } else {
                enCours.setNomComplet(nomComplet);
                enCours.setTelephone(telephone);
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
        String matricule = vue.getMatriculeSelectionne();
        if (matricule == null) {
            JOptionPane.showMessageDialog(vue, "Selectionnez un maitre a supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer le maitre \u00ab " + matricule + " \u00bb ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;

        try {
            dao.supprimer(matricule);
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
        choix.setSelectedFile(new File("maitres.csv"));
        if (choix.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) return;

        String[] entetes = {"matricule", "nomComplet", "telephone"};
        List<String[]> lignes = new ArrayList<>();
        for (Maitre m : affiches) {
            lignes.add(new String[]{
                    m.getMatricule(), m.getNomComplet(),
                    m.getTelephone() == null ? "" : m.getTelephone()});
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
