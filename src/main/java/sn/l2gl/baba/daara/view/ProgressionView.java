package sn.l2gl.baba.daara.view;

import lombok.Getter;
import sn.l2gl.baba.daara.model.models.Progression;
import sn.l2gl.baba.daara.model.models.Talibe;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * VUE (MVC) des progressions : le talibe est choisi dans une liste deroulante.
 * La page peut filtrer les progressions par talibe (exigence de l'enonce).
 */
@Getter
public class ProgressionView extends JPanel {

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Id", "Talibe", "Sourate", "Versets", "Date evaluation", "Appreciation"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);

    // Filtre par talibe
    private final JComboBox<Talibe> comboFiltreTalibe = new JComboBox<>(); // alimente par le controleur
    private final JButton boutonFiltrer = new JButton("Filtrer par talibe");
    private final JButton boutonTout = new JButton("Tout afficher");

    // Formulaire
    private final JComboBox<Talibe> comboTalibe = new JComboBox<>(); // alimente par le controleur
    private final JTextField champSourate = new JTextField(15);
    private final JTextField champNombreVersets = new JTextField(5);
    private final JTextField champDateEvaluation = new JTextField(10); // format AAAA-MM-JJ
    private final JTextField champAppreciation = new JTextField(20);
    private final JButton boutonNouveau = new JButton("Nouveau");
    private final JButton boutonEnregistrer = new JButton("Enregistrer");
    private final JButton boutonSupprimer = new JButton("Supprimer");
    private final JButton boutonExporter = new JButton("Exporter");

    public ProgressionView() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(construireFiltre(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(construireFormulaire(), BorderLayout.SOUTH);
    }

    private JPanel construireFiltre() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Filtre"));
        panel.add(new JLabel("Talibe :"));
        panel.add(comboFiltreTalibe);
        panel.add(boutonFiltrer);
        panel.add(boutonTout);
        return panel;
    }

    private JPanel construireFormulaire() {
        JPanel saisie = new JPanel(new GridLayout(5, 2, 10, 8));
        saisie.setBorder(BorderFactory.createTitledBorder("Progression"));
        saisie.add(new JLabel("Talibe :"));
        saisie.add(comboTalibe);
        saisie.add(new JLabel("Sourate :"));
        saisie.add(champSourate);
        saisie.add(new JLabel("Nombre de versets :"));
        saisie.add(champNombreVersets);
        saisie.add(new JLabel("Date evaluation (AAAA-MM-JJ) :"));
        saisie.add(champDateEvaluation);
        saisie.add(new JLabel("Appreciation :"));
        saisie.add(champAppreciation);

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

    /** Remplit la table a partir des progressions fournies par le controleur. */
    public void afficher(List<Progression> progressions) {
        modele.setRowCount(0);
        for (Progression p : progressions) {
            modele.addRow(new Object[]{
                    p.getId(),
                    p.getTalibe().getPrenom() + " " + p.getTalibe().getNom(),
                    p.getSourate(),
                    p.getNombreVersets(),
                    p.getDateEvaluation() == null ? "" : p.getDateEvaluation().toString(),
                    p.getAppreciation()});
        }
    }

    /** Alimente les deux listes deroulantes de talibes depuis la base (via le controleur). */
    public void chargerTalibes(List<Talibe> talibes) {
        comboTalibe.removeAllItems();
        comboFiltreTalibe.removeAllItems();
        for (Talibe t : talibes) {
            comboTalibe.addItem(t);
            comboFiltreTalibe.addItem(t);
        }
    }

    /** Recopie une progression dans le formulaire (mode edition). */
    public void remplir(Progression p) {
        selectionnerTalibe(p.getTalibe());
        champSourate.setText(p.getSourate());
        champNombreVersets.setText(String.valueOf(p.getNombreVersets()));
        champDateEvaluation.setText(p.getDateEvaluation() == null ? "" : p.getDateEvaluation().toString());
        champAppreciation.setText(p.getAppreciation());
    }

    /** Selectionne dans la combo le talibe correspondant (compare par matricule). */
    private void selectionnerTalibe(Talibe talibe) {
        for (int i = 0; i < comboTalibe.getItemCount(); i++) {
            if (comboTalibe.getItemAt(i).getMatricule().equals(talibe.getMatricule())) {
                comboTalibe.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Vide le formulaire (mode creation). */
    public void reinitialiser() {
        if (comboTalibe.getItemCount() > 0) comboTalibe.setSelectedIndex(0);
        champSourate.setText("");
        champNombreVersets.setText("");
        champDateEvaluation.setText("");
        champAppreciation.setText("");
        table.clearSelection();
        champSourate.requestFocusInWindow();
    }

    /** Id de la ligne selectionnee dans la table, ou null si aucune. */
    public Long getIdSelectionne() {
        int ligne = table.getSelectedRow();
        return ligne < 0 ? null : Long.valueOf(String.valueOf(modele.getValueAt(ligne, 0)));
    }
}
