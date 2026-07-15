package sn.l2gl.baba.daara.view;

import lombok.Getter;
import sn.l2gl.baba.daara.model.models.Classe;
import sn.l2gl.baba.daara.model.models.Maitre;
import sn.l2gl.baba.daara.model.models.Niveau;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * VUE (MVC) des classes : le maitre et le niveau sont choisis dans des listes
 * deroulantes (jamais une saisie libre). Aucune logique metier ici.
 */
@Getter
public class ClasseView extends JPanel {

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Code", "Libelle", "Niveau", "Maitre"}, 0) {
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
    private final JTextField champCode = new JTextField(10);
    private final JTextField champLibelle = new JTextField(20);
    private final JComboBox<Niveau> comboNiveau = new JComboBox<>(Niveau.values());
    private final JComboBox<Maitre> comboMaitre = new JComboBox<>(); // alimente par le controleur
    private final JButton boutonNouveau = new JButton("Nouveau");
    private final JButton boutonEnregistrer = new JButton("Enregistrer");
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonExporter = new JButton("Exporter");

    public ClasseView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(construireRecherche(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(construireFormulaire(), BorderLayout.SOUTH);
    }

    private JPanel construireRecherche() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Recherche par libelle"));
        panel.add(new JLabel("Libelle :"));
        panel.add(champRecherche);
        panel.add(boutonChercher);
        panel.add(boutonTout);
        return panel;
    }

    private JPanel construireFormulaire() {
        JPanel saisie = new JPanel(new GridLayout(4, 2, 10, 8));
        saisie.setBorder(BorderFactory.createTitledBorder("Classe"));
        saisie.add(new JLabel("Code :"));
        saisie.add(champCode);
        saisie.add(new JLabel("Libelle :"));
        saisie.add(champLibelle);
        saisie.add(new JLabel("Niveau :"));
        saisie.add(comboNiveau);
        saisie.add(new JLabel("Maitre :"));
        saisie.add(comboMaitre);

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

    /** Remplit la table a partir des classes fournies par le controleur. */
    public void afficher(List<Classe> classes) {
        modele.setRowCount(0);
        for (Classe c : classes) {
            modele.addRow(new Object[]{
                    c.getCode(), c.getLibelle(),
                    c.getNiveau() == null ? "" : c.getNiveau().name(),
                    c.getMaitre().getNomComplet()});
        }
    }

    /** Alimente la liste deroulante des maitres depuis la base (via le controleur). */
    public void chargerMaitres(List<Maitre> maitres) {
        comboMaitre.removeAllItems();
        for (Maitre m : maitres) {
            comboMaitre.addItem(m);
        }
    }

    /** Recopie une classe dans le formulaire (mode edition). */
    public void remplir(Classe c) {
        champCode.setText(c.getCode());
        champCode.setEditable(false); // le code est la cle primaire : non modifiable
        champLibelle.setText(c.getLibelle());
        comboNiveau.setSelectedItem(c.getNiveau());
        selectionnerMaitre(c.getMaitre());
    }

    /** Selectionne dans la combo le maitre correspondant (compare par matricule). */
    private void selectionnerMaitre(Maitre maitre) {
        for (int i = 0; i < comboMaitre.getItemCount(); i++) {
            if (comboMaitre.getItemAt(i).getMatricule().equals(maitre.getMatricule())) {
                comboMaitre.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Vide le formulaire (mode creation). */
    public void reinitialiser() {
        champCode.setText("");
        champCode.setEditable(true);
        champLibelle.setText("");
        if (comboNiveau.getItemCount() > 0) comboNiveau.setSelectedIndex(0);
        if (comboMaitre.getItemCount() > 0) comboMaitre.setSelectedIndex(0);
        table.clearSelection();
        champCode.requestFocusInWindow();
    }

    /** Code de la ligne selectionnee dans la table, ou null si aucune. */
    public String getCodeSelectionne() {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : String.valueOf(modele.getValueAt(ligne, 0));
    }
}
