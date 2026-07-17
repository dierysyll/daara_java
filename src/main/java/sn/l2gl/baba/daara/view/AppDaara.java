package sn.l2gl.baba.daara.view;

import sn.l2gl.baba.daara.controller.ClasseController;
import sn.l2gl.baba.daara.controller.MaitreController;
import sn.l2gl.baba.daara.controller.ProgressionController;
import sn.l2gl.baba.daara.controller.TalibeController;
import sn.l2gl.baba.daara.util.HibernateUtil;

import javax.swing.*;
import java.awt.*;

/**
 * Fenetre principale de l'application « Gestion d'une Daara » (Hibernate + Swing, MVC).
 *
 * Pour chaque entite : on instancie la Vue (composants), puis le Controleur
 * (logique) — l'ordre Modele -> Vue -> Controleur du pattern MVC.
 *
 * La navigation se fait « par page » : le menu « Affichage » remplace le contenu
 * central de la fenetre par la vue choisie.
 */
public class AppDaara {

    // VUES (affichees une a la fois comme page centrale)
    private final MaitreView maitreView = new MaitreView();
    private final ClasseView classeView = new ClasseView();
    private final TalibeView talibeView = new TalibeView();
    private final ProgressionView progressionView = new ProgressionView();

    // CONTROLEURS (branchent les ecouteurs sur les vues, agissent sur les DAO)
    private final MaitreController maitreController = new MaitreController(maitreView);
    private final ClasseController classeController = new ClasseController(classeView);
    private final TalibeController talibeController = new TalibeController(talibeView);
    private final ProgressionController progressionController = new ProgressionController(progressionView);

    public AppDaara() {
        JFrame fenetre = new JFrame("Gestion d'une Daara \u2014 Hibernate + Swing (MVC)");
        fenetre.setSize(1000, 650);
        fenetre.setLocationRelativeTo(null);
        fenetre.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // fermeture geree manuellement

        fenetre.setJMenuBar(construireMenu(fenetre));

        // Page d'accueil : la vue des maitres.
        afficherMaitres(fenetre);
        fenetre.setVisible(true);

        fenetre.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                quitter(fenetre);
            }
        });
    }

    private JMenuBar construireMenu(JFrame fenetre) {
        JMenuBar barre = new JMenuBar();

        JMenu menuFichier = new JMenu("Fichier");
        JMenuItem itemRafraichir = new JMenuItem("Rafraichir tout");
        JMenuItem itemQuitter = new JMenuItem("Quitter");
        itemRafraichir.addActionListener(e -> rafraichirTout());
        itemQuitter.addActionListener(e -> quitter(fenetre));
        menuFichier.add(itemRafraichir);
        menuFichier.addSeparator();
        menuFichier.add(itemQuitter);

        JMenu menuAffichage = new JMenu("Affichage");
        JMenuItem itemMaitres = new JMenuItem("Maitres");
        JMenuItem itemClasses = new JMenuItem("Classes");
        JMenuItem itemTalibes = new JMenuItem("Talibes");
        JMenuItem itemProgressions = new JMenuItem("Progressions");
        // Chaque item remplace la page centrale par la vue correspondante.
        itemMaitres.addActionListener(e -> afficherMaitres(fenetre));
        itemClasses.addActionListener(e -> afficherClasses(fenetre));
        itemTalibes.addActionListener(e -> afficherTalibes(fenetre));
        itemProgressions.addActionListener(e -> afficherProgressions(fenetre));
        menuAffichage.add(itemMaitres);
        menuAffichage.add(itemClasses);
        menuAffichage.add(itemTalibes);
        menuAffichage.add(itemProgressions);

        JMenu menuAide = new JMenu("Aide");
        JMenuItem itemDocumentation = new JMenuItem("Documentation");
        itemDocumentation.addActionListener(e -> afficherDocumentation(fenetre));
        JMenuItem itemApropos = new JMenuItem("A propos");
        itemApropos.addActionListener(e -> afficherApropos(fenetre));
        menuAide.add(itemDocumentation);
        menuAide.add(itemApropos);

        barre.add(menuFichier);
        barre.add(menuAffichage);
        barre.add(menuAide);
        return barre;
    }

    // ----- Pages « entites » -------------------------------------------------

    private void afficherMaitres(JFrame fenetre) {
        maitreController.rafraichir();
        afficherPage(fenetre, maitreView);
    }

    private void afficherClasses(JFrame fenetre) {
        classeController.rafraichir();
        afficherPage(fenetre, classeView);
    }

    private void afficherTalibes(JFrame fenetre) {
        talibeController.rafraichir();
        afficherPage(fenetre, talibeView);
    }

    private void afficherProgressions(JFrame fenetre) {
        progressionController.rafraichir();
        afficherPage(fenetre, progressionView);
    }

    // ----- Pages « Aide » ----------------------------------------------------

    /** Remplace la page centrale par la documentation de l'application. */
    private void afficherDocumentation(JFrame fenetre) {
        String texte =
                "DOCUMENTATION \u2014 Gestion d'une Daara\n"
                + "===================================\n\n"
                + "Application Hibernate (JPA) + Java Swing, architecture MVC.\n\n"
                + "PAGES\n"
                + "-----\n"
                + "\u2022 Maitres      : gerer les maitres (serignes) de la daara.\n"
                + "\u2022 Classes      : gerer les classes (halqas), chacune encadree par un maitre.\n"
                + "\u2022 Talibes      : gerer les talibes, chacun rattache a une classe.\n"
                + "\u2022 Progressions : suivre la memorisation du Coran de chaque talibe.\n\n"
                + "RELATIONS\n"
                + "---------\n"
                + "\u2022 Classe      -> 1 Maitre  (ManyToOne)\n"
                + "\u2022 Talibe      -> 1 Classe  (ManyToOne)\n"
                + "\u2022 Progression -> 1 Talibe  (ManyToOne)\n\n"
                + "REGLES METIER\n"
                + "-------------\n"
                + "\u2022 Un maitre encadrant des classes ne peut pas etre supprime.\n"
                + "\u2022 Une classe contenant des talibes ne peut pas etre supprimee.\n"
                + "\u2022 Supprimer un talibe supprime aussi ses progressions (cascade).\n"
                + "\u2022 Une progression exige une sourate non vide et un nombre de versets >= 0.\n\n"
                + "Chaque page offre : lister, rechercher, ajouter, modifier, supprimer, exporter en CSV.\n"
                + "Astuce : utilisez le menu « Affichage » pour changer de page.";
        afficherTexte(fenetre, texte);
    }

    /** Remplace la page centrale par les informations « A propos ». */
    private void afficherApropos(JFrame fenetre) {
        String texte =
                "A PROPOS\n"
                + "========\n\n"
                + "Gestion d'une Daara\n"
                + "Projet d'examen \u2014 ISI, Licence 2 Genie Logiciel.\n"
                + "Hibernate (JPA) + Java Swing, architecture MVC.\n\n"
                + "Entites : Maitre, Classe, Talibe, Progression\n"
                + "\u2022 Classe      -> 1 Maitre  (ManyToOne)\n"
                + "\u2022 Talibe      -> 1 Classe  (ManyToOne)\n"
                + "\u2022 Progression -> 1 Talibe  (ManyToOne)";
        afficherTexte(fenetre, texte);
    }

    /** Affiche un texte (lecture seule) comme page centrale de la fenetre. */
    private void afficherTexte(JFrame fenetre, String texte) {
        JTextArea zoneTexte = new JTextArea(texte);
        zoneTexte.setEditable(false);
        zoneTexte.setLineWrap(true);
        zoneTexte.setWrapStyleWord(true);
        zoneTexte.setMargin(new Insets(12, 12, 12, 12));
        zoneTexte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        zoneTexte.setCaretPosition(0);
        afficherPage(fenetre, new JScrollPane(zoneTexte));
    }

    /** Remplace le contenu central de la fenetre par le composant donne. */
    private void afficherPage(JFrame fenetre, Component page) {
        fenetre.getContentPane().removeAll();
        fenetre.add(page, BorderLayout.CENTER);
        fenetre.revalidate();
        fenetre.repaint();
    }

    private void rafraichirTout() {
        maitreController.rafraichir();
        classeController.rafraichir();
        talibeController.rafraichir();
        progressionController.rafraichir();
    }

    private void quitter(JFrame fenetre) {
        int confirmation = JOptionPane.showConfirmDialog(fenetre,
                "Quitter l'application ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;
        HibernateUtil.shutdown();
        fenetre.dispose();
        System.exit(0);
    }

    /** Lance l'application sur l'Event Dispatch Thread. */
    public static void lancer() {
        SwingUtilities.invokeLater(AppDaara::new);
    }

    public static void main(String[] args) {
        lancer();
    }
}
