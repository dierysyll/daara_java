package sn.l2gl.baba.daara.view;

import lombok.Getter;
import sn.l2gl.baba.daara.model.models.Classe;
import sn.l2gl.baba.daara.model.models.Talibe;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * VUE (MVC) des talibes : la classe est choisie dans une liste deroulante.
 * Double filtre : recherche par nom ET filtre par classe.
 */
@Getter
public class TalibeView extends JPanel {

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Matricule", "Prenom", "Nom", "Date naissance", "Classe"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    // Recherche : par nom + filtre par classe
    private final JTextField champRecherche = new JTextField(15);
    private final JComboBox<Classe> comboFiltreClasse = new JComboBox<>(); // alimente par le controleur
    private final JButton boutonChercher = new JButton("Rechercher");
    private final JButton boutonFiltrerClasse = new JButton("Filtrer par classe");
    private final JButton boutonTout = new JButton("Tout afficher");

    // Formulaire
    private final JTextField champMatricule = new JTextField(10);
    private final JTextField champPrenom = new JTextField(15);
    private final JTextField champNom = new JTextField(15);
    private final JTextField champDateNaissance = new JTextField(10); // format AAAA-MM-JJ
    private final JTextField champNomTuteur = new JTextField(15);
    private final JTextField champTelephoneTuteur = new JTextField(15);
    private final JComboBox<Classe> comboClasse = new JComboBox<>(); // alimente par le controleur
    private final JButton boutonNouveau = new JButton("Nouveau");
    private final JButton boutonEnregistrer = new JButton("Enregistrer");
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonExporter = new JButton("Exporter");

    public TalibeView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(construireRecherche(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(construireFormulaire(), BorderLayout.SOUTH);
    }

    private JPanel construireRecherche() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche"));
        panel.add(new JLabel("Nom :"));
        panel.add(champRecherche);
        panel.add(boutonChercher);
        panel.add(new JLabel("Classe :"));
        panel.add(comboFiltreClasse);
        panel.add(boutonFiltrerClasse);
        panel.add(boutonTout);
        return panel;
    }

    private JPanel construireFormulaire() {
        JPanel saisie = new JPanel(new GridLayout(7, 2, 10, 8));
        saisie.setBorder(BorderFactory.createTitledBorder("Talibe"));
        saisie.add(new JLabel("Matricule :"));
        saisie.add(champMatricule);
        saisie.add(new JLabel("Prenom :"));
        saisie.add(champPrenom);
        saisie.add(new JLabel("Nom :"));
        saisie.add(champNom);
        saisie.add(new JLabel("Date naissance (AAAA-MM-JJ) :"));
        saisie.add(champDateNaissance);
        saisie.add(new JLabel("Nom du tuteur :"));
        saisie.add(champNomTuteur);
        saisie.add(new JLabel("Telephone tuteur :"));
        saisie.add(champTelephoneTuteur);
        saisie.add(new JLabel("Classe :"));
        saisie.add(comboClasse);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        actions.add(boutonNouveau);
        actions.add(boutonEnregistrer);
        actions.add(boutonSupprimer);
        actions.add(boutonExporter);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(saisie, BorderLayout.CENTER);
        bas.add(actions, BorderLayout.SOUTH);
        return bas;
    }

    // --- Methodes appelees par le controleur ---

    /** Remplit la table a partir des talibes fournis par le controleur. */
    public void afficher(List<Talibe> talibes) {
        modele.setRowCount(0);
        for (Talibe t : talibes) {
            modele.addRow(new Object[]{
                    t.getMatricule(), t.getPrenom(), t.getNom(),
                    t.getDateNaissance() == null ? "" : t.getDateNaissance().toString(),
                    t.getClasse().getLibelle()});
        }
    }

    /** Alimente les deux listes deroulantes de classes depuis la base (via le controleur). */
    public void chargerClasses(List<Classe> classes) {
        comboClasse.removeAllItems();
        comboFiltreClasse.removeAllItems();
        for (Classe c : classes) {
            comboClasse.addItem(c);
            comboFiltreClasse.addItem(c);
        }
    }

    /** Recopie un talibe dans le formulaire (mode edition). */
    public void remplir(Talibe t) {
        champMatricule.setText(t.getMatricule());
        champMatricule.setEditable(false); // le matricule est la cle primaire : non modifiable
        champPrenom.setText(t.getPrenom());
        champNom.setText(t.getNom());
        champDateNaissance.setText(t.getDateNaissance() == null ? "" : t.getDateNaissance().toString());
        champNomTuteur.setText(t.getNomTuteur());
        champTelephoneTuteur.setText(t.getTelephoneTuteur());
        selectionnerClasse(t.getClasse());
    }

    /** Selectionne dans la combo la classe correspondante (compare par code). */
    private void selectionnerClasse(Classe classe) {
        for (int i = 0; i < comboClasse.getItemCount(); i++) {
            if (comboClasse.getItemAt(i).getCode().equals(classe.getCode())) {
                comboClasse.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Vide le formulaire (mode creation). */
    public void reinitialiser() {
        champMatricule.setText("");
        champMatricule.setEditable(true);
        champPrenom.setText("");
        champNom.setText("");
        champDateNaissance.setText("");
        champNomTuteur.setText("");
        champTelephoneTuteur.setText("");
        if (comboClasse.getItemCount() > 0) comboClasse.setSelectedIndex(0);
        table.clearSelection();
        champMatricule.requestFocusInWindow();
    }

    /** Matricule de la ligne selectionnee dans la table, ou null si aucune. */
    public String getMatriculeSelectionne() {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : String.valueOf(modele.getValueAt(ligne, 0));
    }
}
