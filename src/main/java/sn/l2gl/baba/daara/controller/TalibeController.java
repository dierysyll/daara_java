package sn.l2gl.baba.daara.controller;

import sn.l2gl.baba.daara.exception.DaaraException;
import sn.l2gl.baba.daara.model.dao.ClasseDao;
import sn.l2gl.baba.daara.model.dao.TalibeDao;
import sn.l2gl.baba.daara.model.models.Classe;
import sn.l2gl.baba.daara.model.models.Talibe;
import sn.l2gl.baba.daara.util.CsvExporter;
import sn.l2gl.baba.daara.view.TalibeView;

import javax.swing.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * CONTROLEUR (MVC) des talibes : double filtre (nom + classe), saisie de date
 * au format AAAA-MM-JJ, suppression en cascade des progressions (geree par le DAO).
 */
public class TalibeController {

    private final TalibeDao dao = new TalibeDao();
    private final ClasseDao classeDao = new ClasseDao(); // pour alimenter les combos de classes
    private final TalibeView vue;

    private Talibe enCours;
    private List<Talibe> affiches = new ArrayList<>();

    public TalibeController(TalibeView vue) {
        this.vue = vue;

        vue.getBoutonChercher().addActionListener(e -> rechercher());
        vue.getBoutonFiltrerClasse().addActionListener(e -> filtrerParClasse());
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

    /** Recharge la table ET les listes deroulantes de classes depuis la base. */
    public void rafraichir() {
        vue.chargerClasses(classeDao.listerTous()); // combo alimentee depuis la base
        affiches = dao.listerTous();
        vue.afficher(affiches);
    }

    private void rechercher() {
        String texte = vue.getChampRecherche().getText().trim();
        affiches = texte.isEmpty() ? dao.listerTous() : dao.rechercherParNom(texte);
        vue.afficher(affiches);
    }

    private void filtrerParClasse() {
        Classe classe = (Classe) vue.getComboFiltreClasse().getSelectedItem();
        if (classe == null) return;
        affiches = dao.listerParClasse(classe.getCode());
        vue.afficher(affiches);
    }

    private void remplirDepuisSelection() {
        String matricule = vue.getMatriculeSelectionne();
        if (matricule == null) return;
        dao.trouver(matricule).ifPresent(t -> {
            enCours = t;
            vue.remplir(t);
        });
    }

    private void enregistrer() {
        String matricule = vue.getChampMatricule().getText().trim();
        String prenom = vue.getChampPrenom().getText().trim();
        String nom = vue.getChampNom().getText().trim();
        String texteDate = vue.getChampDateNaissance().getText().trim();
        String nomTuteur = vue.getChampNomTuteur().getText().trim();
        String telephoneTuteur = vue.getChampTelephoneTuteur().getText().trim();
        Classe classe = (Classe) vue.getComboClasse().getSelectedItem();

        if (matricule.isEmpty() || prenom.isEmpty() || nom.isEmpty()) {
            JOptionPane.showMessageDialog(vue, "Le matricule, le prenom et le nom sont obligatoires.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (classe == null) {
            JOptionPane.showMessageDialog(vue,
                    "Un talibe doit obligatoirement etre rattache a une classe. Creez d'abord une classe.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate dateNaissance = null;
        if (!texteDate.isEmpty()) {
            try {
                dateNaissance = LocalDate.parse(texteDate); // format attendu : AAAA-MM-JJ
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(vue, "Date invalide. Format attendu : AAAA-MM-JJ (ex : 2012-05-10).",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        try {
            if (enCours == null) {
                dao.inserer(new Talibe(matricule, prenom, nom, dateNaissance,
                        nomTuteur, telephoneTuteur, classe));
            } else {
                enCours.setPrenom(prenom);
                enCours.setNom(nom);
                enCours.setDateNaissance(dateNaissance);
                enCours.setNomTuteur(nomTuteur);
                enCours.setTelephoneTuteur(telephoneTuteur);
                enCours.setClasse(classe);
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
            JOptionPane.showMessageDialog(vue, "Selectionnez un talibe a supprimer.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(vue,
                "Supprimer le talibe \u00ab " + matricule + " \u00bb ?\n"
                        + "Ses progressions seront egalement supprimees (cascade).",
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
        choix.setSelectedFile(new File("talibes.csv"));
        if (choix.showSaveDialog(vue) != JFileChooser.APPROVE_OPTION) return;

        String[] entetes = {"matricule", "prenom", "nom", "dateNaissance", "classe"};
        List<String[]> lignes = new ArrayList<>();
        for (Talibe t : affiches) {
            lignes.add(new String[]{
                    t.getMatricule(), t.getPrenom(), t.getNom(),
                    t.getDateNaissance() == null ? "" : t.getDateNaissance().toString(),
                    t.getClasse().getCode()});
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
