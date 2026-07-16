package sn.l2gl.baba.daara.view;

import lombok.Getter;
import sn.l2gl.baba.daara.model.models.Maitre;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * VUE (MVC) des maitres : uniquement des composants Swing, aucune logique metier
 * ni acces base de donnees. Le controleur branche les ecouteurs et appelle ces methodes.
 */
@Getter
public class MaitreView extends JPanel {

    // Table en lecture seule (l'edition passe par le formulaire)
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Matricule", "Nom complet", "Telephone"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    // Recherche
    private final JTextField champRecherche = new JTextField(20);
    private final JButton boutonChercher = new JButton("Rechercher");
    private final JButton boutonTout = new JButton("Tout afficher");

    // Formulaire
    private final JTextField champMatricule = new JTextField(10);
    private final JTextField champNomComplet = new JTextField(20);
    private final JTextField champTelephone = new JTextField(15);
    private final JButton boutonNouveau = new JButton("Nouveau");
    private final JButton boutonEnregistrer = new JButton("Enregistrer");
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonExporter = new JButton("Exporter");

    public MaitreView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(construireRecherche(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(construireFormulaire(), BorderLayout.SOUTH);
    }

    private JPanel construireRecherche() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche par nom"));
        panel.add(new JLabel("Nom :"));
        panel.add(champRecherche);
        panel.add(boutonChercher);
        panel.add(boutonTout);
        return panel;
    }

    private JPanel construireFormulaire() {
        JPanel saisie = new JPanel(new GridLayout(3, 2, 10, 8));
        saisie.setBorder(BorderFactory.createTitledBorder("Maitre"));
        saisie.add(new JLabel("Matricule :"));
        saisie.add(champMatricule);
        saisie.add(new JLabel("Nom complet :"));
        saisie.add(champNomComplet);
        saisie.add(new JLabel("Telephone :"));
        saisie.add(champTelephone);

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

    // --- Methodes appelees par le controleur pour rafraichir l'affichage ---

    /** Remplit la table a partir des maitres fournis par le controleur. */
    public void afficher(List<Maitre> maitres) {
        modele.setRowCount(0);
        for (Maitre m : maitres) {
            modele.addRow(new Object[]{m.getMatricule(), m.getNomComplet(), m.getTelephone()});
        }
    }

    /** Recopie un maitre dans le formulaire (mode edition). */
    public void remplir(Maitre m) {
        champMatricule.setText(m.getMatricule());
        champMatricule.setEditable(false); // le matricule est la cle primaire : non modifiable
        champNomComplet.setText(m.getNomComplet());
        champTelephone.setText(m.getTelephone());
    }

    /** Vide le formulaire (mode creation). */
    public void reinitialiser() {
        champMatricule.setText("");
        champMatricule.setEditable(true);
        champNomComplet.setText("");
        champTelephone.setText("");
        table.clearSelection();
        champMatricule.requestFocusInWindow();
    }

    /** Matricule de la ligne selectionnee dans la table, ou null si aucune. */
    public String getMatriculeSelectionne() {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : String.valueOf(modele.getValueAt(ligne, 0));
    }
}
